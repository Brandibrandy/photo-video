package com.phototovideo.servlet;

import com.phototovideo.model.MediaRequest;
import com.phototovideo.model.SupportedFormat;
import com.phototovideo.service.MediaProcessorService;
import com.phototovideo.service.VideoCreationService;
import com.phototovideo.util.FileUtil;
import com.phototovideo.util.JsonUtil;
import org.apache.commons.fileupload.FileItem;
import org.apache.commons.fileupload.disk.DiskFileItemFactory;
import org.apache.commons.fileupload.servlet.ServletFileUpload;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@WebServlet("/api/upload")
public class UploadServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(UploadServlet.class);
    
    private static final int MAX_MEMORY_SIZE = 1024 * 1024 * 10;
    private static final int MAX_REQUEST_SIZE = 1024 * 1024 * 200;
    
    private MediaProcessorService mediaProcessorService;
    private VideoCreationService videoCreationService;
    
    @Override
    public void init() throws ServletException {
        super.init();
        mediaProcessorService = new MediaProcessorService();
        videoCreationService = new VideoCreationService();
        
        try {
            FileUtil.initializeDirectories();
        } catch (IOException e) {
            logger.error("Failed to initialize directories", e);
            throw new ServletException("Failed to initialize application directories", e);
        }
        
        logger.info("UploadServlet initialized successfully");
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        if (!ServletFileUpload.isMultipartContent(request)) {
            JsonUtil.sendError(response, HttpServletResponse.SC_BAD_REQUEST, 
                              "Request must be multipart/form-data");
            return;
        }
        
        HttpSession session = request.getSession(true);
        String sessionId = session.getId();
        
        try {
            DiskFileItemFactory factory = new DiskFileItemFactory();
            factory.setSizeThreshold(MAX_MEMORY_SIZE);
            factory.setRepository(FileUtil.getTempDir());
            
            ServletFileUpload upload = new ServletFileUpload(factory);
            upload.setSizeMax(MAX_REQUEST_SIZE);
            
            List<FileItem> items = upload.parseRequest(request);
            
            File photoFile = null;
            File audioFile = null;
            String photoContentType = null;
            String audioContentType = null;
            String photoFilename = null;
            String audioFilename = null;
            
            for (FileItem item : items) {
                if (item.isFormField()) {
                    continue;
                }
                
                String fieldName = item.getFieldName();
                String contentType = item.getContentType();
                String filename = item.getName();
                
                if (filename == null || filename.isEmpty()) {
                    continue;
                }
                
                filename = new File(filename).getName();
                
                if ("photo".equals(fieldName)) {
                    photoContentType = contentType;
                    photoFilename = filename;
                    File uploadDir = FileUtil.getSessionUploadDir(sessionId);
                    photoFile = FileUtil.saveUploadedFile(item, uploadDir, filename);
                } else if ("audio".equals(fieldName)) {
                    audioContentType = contentType;
                    audioFilename = filename;
                    File uploadDir = FileUtil.getSessionUploadDir(sessionId);
                    audioFile = FileUtil.saveUploadedFile(item, uploadDir, filename);
                }
            }
            
            if (photoFile == null || audioFile == null) {
                throw new Exception("Both photo and audio files are required");
            }
            
            MediaProcessorService.ValidationResult photoValidation = 
                mediaProcessorService.validatePhoto(photoFile, photoContentType);
            
            if (!photoValidation.isValid()) {
                throw new Exception("Photo validation failed: " + photoValidation.getErrorMessage());
            }
            
            MediaProcessorService.ValidationResult audioValidation = 
                mediaProcessorService.validateAudio(audioFile, audioContentType);
            
            if (!audioValidation.isValid()) {
                throw new Exception("Audio validation failed: " + audioValidation.getErrorMessage());
            }
            
            MediaProcessorService.DimensionResult dimensions = 
                mediaProcessorService.determineOptimalDimensions(
                    photoValidation.getWidth(),
                    photoValidation.getHeight(),
                    VideoCreationService.getDefaultVideoWidth(),
                    VideoCreationService.getDefaultVideoHeight()
                );
            
            MediaRequest mediaRequest = new MediaRequest();
            mediaRequest.setSessionId(sessionId);
            mediaRequest.setPhotoPath(photoFile.getAbsolutePath());
            mediaRequest.setAudioPath(audioFile.getAbsolutePath());
            mediaRequest.setPhotoFilename(photoFilename);
            mediaRequest.setAudioFilename(audioFilename);
            mediaRequest.setAudioDurationSeconds(30); // Default
            mediaRequest.setVideoWidth(dimensions.getWidth());
            mediaRequest.setVideoHeight(dimensions.getHeight());
            
            File outputDir = FileUtil.getSessionOutputDir(sessionId);
            String outputFilename = String.format("video_%s.mp4", 
                                   UUID.randomUUID().toString().substring(0, 8));
            mediaRequest.setOutputPath(new File(outputDir, outputFilename).getAbsolutePath());
            mediaRequest.setOutputFilename(outputFilename);
            
            session.setAttribute("currentRequestId", mediaRequest.getRequestId());
            
            videoCreationService.submitJob(mediaRequest);
            
            Map<String, Object> data = new HashMap<>();
            data.put("requestId", mediaRequest.getRequestId());
            data.put("photoSize", photoFile.length());
            data.put("audioSize", audioFile.length());
            data.put("audioDuration", 30);
            data.put("videoWidth", dimensions.getWidth());
            data.put("videoHeight", dimensions.getHeight());
            
            JsonUtil.sendSuccess(response, "Files uploaded successfully, processing started", data);
            
        } catch (Exception e) {
            logger.error("Upload failed for session: {}", sessionId, e);
            JsonUtil.sendError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, 
                              "Upload failed: " + e.getMessage());
        }
    }
}