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
 * Servlet for manually triggering video combination
 */
@WebServlet("/api/combine")
public class CombineServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(CombineServlet.class);
    
    private VideoCreationService videoCreationService;
    
    @Override
    public void init() throws ServletException {
        super.init();
        videoCreationService = new VideoCreationService();
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        HttpSession session = request.getSession(false);
        if (session == null) {
            JsonUtil.sendError(response, HttpServletResponse.SC_UNAUTHORIZED, 
                              "No session found");
            return;
        }
        
        String requestId = (String) session.getAttribute("currentRequestId");
        
        if (requestId == null || requestId.isEmpty()) {
            JsonUtil.sendError(response, HttpServletResponse.SC_BAD_REQUEST, 
                              "No pending request found. Please upload files first.");
            return;
        }
        
        MediaRequest mediaRequest = videoCreationService.getJobStatus(requestId);
        
        if (mediaRequest == null) {
            JsonUtil.sendError(response, HttpServletResponse.SC_NOT_FOUND, 
                              "Request not found");
            return;
        }
        
        if (mediaRequest.isProcessing()) {
            JsonUtil.sendStatus(response, false, "Video is already being processed");
            return;
        }
        
        if (mediaRequest.isCompleted()) {
            JsonUtil.sendStatus(response, true, "Video already completed");
            return;
        }
        
        // Resubmit job if failed or pending
        videoCreationService.submitJob(mediaRequest);
        
        Map<String, String> data = new HashMap<>();
        data.put("requestId", requestId);
        JsonUtil.sendSuccess(response, "Video combination started", data);
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        JsonUtil.sendError(response, HttpServletResponse.SC_METHOD_NOT_ALLOWED, 
                          "GET method not supported for combine endpoint");
    }
}