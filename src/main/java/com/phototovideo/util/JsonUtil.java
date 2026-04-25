package com.phototovideo.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * Utility class for JSON operations
 */
public class JsonUtil {
    private static final Logger logger = LoggerFactory.getLogger(JsonUtil.class);
    private static final Gson gson = new GsonBuilder()
            .setPrettyPrinting()
            .disableHtmlEscaping()
            .create();
    
    /**
     * Convert object to JSON string
     */
    public static String toJson(Object object) {
        return gson.toJson(object);
    }
    
    /**
     * Convert JSON string to object
     */
    public static <T> T fromJson(String json, Class<T> classOfT) {
        return gson.fromJson(json, classOfT);
    }
    
    /**
     * Send JSON response
     */
    public static void sendJsonResponse(HttpServletResponse response, int statusCode, Object data) 
            throws IOException {
        response.setStatus(statusCode);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        PrintWriter out = response.getWriter();
        out.print(toJson(data));
        out.flush();
    }
    
    /**
     * Send success response
     */
    public static void sendSuccess(HttpServletResponse response, String message, Object data) 
            throws IOException {
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", message);
        result.put("data", data);
        result.put("timestamp", LocalDateTime.now().toString());
        sendJsonResponse(response, HttpServletResponse.SC_OK, result);
    }
    
    /**
     * Send error response
     */
    public static void sendError(HttpServletResponse response, int statusCode, String errorMessage) 
            throws IOException {
        Map<String, Object> error = new HashMap<>();
        error.put("success", false);
        error.put("error", errorMessage);
        error.put("timestamp", LocalDateTime.now().toString());
        sendJsonResponse(response, statusCode, error);
    }
    
    /**
     * Send simple status response
     */
    public static void sendStatus(HttpServletResponse response, boolean success, String message) 
            throws IOException {
        Map<String, Object> status = new HashMap<>();
        status.put("success", success);
        status.put("message", message);
        sendJsonResponse(response, HttpServletResponse.SC_OK, status);
    }
    
    /**
     * Create progress JSON object
     */
    public static JsonObject createProgressResponse(String requestId, double progress, 
                                                    String status, String message) {
        JsonObject json = new JsonObject();
        json.addProperty("requestId", requestId);
        json.addProperty("progress", progress);
        json.addProperty("status", status);
        json.addProperty("message", message);
        json.addProperty("timestamp", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        return json;
    }
    
    /**
     * Create download response
     */
    public static JsonObject createDownloadResponse(String requestId, String downloadUrl, 
                                                   String filename, long fileSize) {
        JsonObject json = new JsonObject();
        json.addProperty("requestId", requestId);
        json.addProperty("downloadUrl", downloadUrl);
        json.addProperty("filename", filename);
        json.addProperty("fileSize", fileSize);
        json.addProperty("fileSizeHuman", FileUtil.getHumanReadableSize(fileSize));
        return json;
    }
}