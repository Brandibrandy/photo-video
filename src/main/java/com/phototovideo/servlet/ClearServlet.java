package com.phototovideo.servlet;

import com.phototovideo.util.FileUtil;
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

/**
 * Servlet for clearing session files and data
 */
@WebServlet("/api/clear")
public class ClearServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(ClearServlet.class);
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        HttpSession session = request.getSession(false);
        
        if (session != null) {
            String sessionId = session.getId();
            
            // Clean up session files
            FileUtil.cleanupSession(sessionId);
            
            // Clear session attributes
            session.removeAttribute("currentRequestId");
            
            // Invalidate session if requested
            String invalidateParam = request.getParameter("invalidate");
            if ("true".equals(invalidateParam)) {
                session.invalidate();
                logger.info("Session invalidated and cleaned up: {}", sessionId);
                JsonUtil.sendSuccess(response, "Session cleared and invalidated", null);
            } else {
                logger.info("Session files cleaned up: {}", sessionId);
                JsonUtil.sendSuccess(response, "Session files cleared successfully", null);
            }
        } else {
            JsonUtil.sendSuccess(response, "No active session to clear", null);
        }
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        // Also support GET for ease of use
        doPost(request, response);
    }
}