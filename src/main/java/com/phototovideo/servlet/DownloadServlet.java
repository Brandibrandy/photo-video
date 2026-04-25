package com.phototovideo.servlet;

import com.phototovideo.model.MediaRequest;
import com.phototovideo.service.VideoCreationService;
import com.phototovideo.util.FileUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;

/**
 * Servlet for downloading completed videos
 */
@WebServlet("/api/download")
public class DownloadServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(DownloadServlet.class);
    
    private VideoCreationService videoCreationService;
    
    @Override
    public void init() throws ServletException {
        super.init();
        videoCreationService = new VideoCreationService();
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String requestId = request.getParameter("requestId");
        
        if (requestId == null || requestId.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Request ID is required");
            return;
        }
        
        MediaRequest mediaRequest = videoCreationService.getJobStatus(requestId);
        
        if (mediaRequest == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Request not found");
            return;
        }
        
        if (!mediaRequest.isCompleted()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, 
                             "Video is not ready yet. Status: " + mediaRequest.getStatus().getDisplayName());
            return;
        }
        
        File videoFile = new File(mediaRequest.getOutputPath());
        
        if (!FileUtil.isValidFile(videoFile)) {
            logger.error("Video file not found: {}", mediaRequest.getOutputPath());
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Video file not found");
            return;
        }
        
        // Set response headers for download
        response.setContentType("video/mp4");
        response.setHeader("Content-Disposition", 
                          String.format("attachment; filename=\"%s\"", mediaRequest.getOutputFilename()));
        response.setHeader("Content-Length", String.valueOf(videoFile.length()));
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setHeader("Expires", "0");
        
        // Stream the file
        try (FileInputStream inputStream = new FileInputStream(videoFile);
             OutputStream outputStream = response.getOutputStream()) {
            
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
            outputStream.flush();
            
            logger.info("Downloaded video: {} ({} bytes)", 
                       mediaRequest.getOutputFilename(), videoFile.length());
            
        } catch (IOException e) {
            logger.error("Error streaming video file", e);
            if (!response.isCommitted()) {
                response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error downloading file");
            }
        }
    }
}