package com.phototovideo.servlet;

import com.phototovideo.model.MediaRequest;
import com.phototovideo.service.VideoCreationService;
import com.phototovideo.util.JsonUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Servlet for checking video processing status
 */
@WebServlet("/api/status")
public class StatusServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(StatusServlet.class);
    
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
        
        // If no requestId provided, try to get from session
        if (requestId == null || requestId.isEmpty()) {
            HttpSession session = request.getSession(false);
            if (session != null) {
                requestId = (String) session.getAttribute("currentRequestId");
            }
        }
        
        if (requestId == null || requestId.isEmpty()) {
            JsonUtil.sendError(response, HttpServletResponse.SC_BAD_REQUEST, 
                              "No request ID provided");
            return;
        }
        
        MediaRequest mediaRequest = videoCreationService.getJobStatus(requestId);
        
        if (mediaRequest == null) {
            JsonUtil.sendError(response, HttpServletResponse.SC_NOT_FOUND, 
                              "Request not found");
            return;
        }
        
        // Build status response
        Map<String, Object> statusData = new HashMap<>();
        statusData.put("requestId", mediaRequest.getRequestId());
        statusData.put("status", mediaRequest.getStatus().name());
        statusData.put("statusDisplay", mediaRequest.getStatus().getDisplayName());
        statusData.put("progress", mediaRequest.getProgress());
        
        if (mediaRequest.isCompleted()) {
            statusData.put("downloadUrl", "/api/download?requestId=" + mediaRequest.getRequestId());
            statusData.put("filename", mediaRequest.getOutputFilename());
        }
        
        if (mediaRequest.isFailed()) {
            statusData.put("errorMessage", mediaRequest.getErrorMessage());
        }
        
        statusData.put("createdAt", mediaRequest.getCreatedAt().toString());
        statusData.put("updatedAt", mediaRequest.getUpdatedAt().toString());
        
        JsonUtil.sendSuccess(response, "Status retrieved successfully", statusData);
    }
}