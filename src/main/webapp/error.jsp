<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true"%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Something went wrong - PhotoToVideo</title>
    
    <!-- Font Awesome -->
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    
    <!-- Google Fonts -->
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700;800&display=swap" rel="stylesheet">
    
    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
        }
        
        body {
            font-family: 'Inter', sans-serif;
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            min-height: 100vh;
            display: flex;
            align-items: center;
            justify-content: center;
            padding: 20px;
        }
        
        .error-container {
            text-align: center;
            max-width: 500px;
            width: 100%;
            background: white;
            border-radius: 24px;
            padding: 3rem 2rem;
            box-shadow: 0 20px 40px rgba(0,0,0,0.2);
            animation: fadeInUp 0.6s ease;
        }
        
        @keyframes fadeInUp {
            from {
                opacity: 0;
                transform: translateY(30px);
            }
            to {
                opacity: 1;
                transform: translateY(0);
            }
        }
        
        .error-icon {
            font-size: 5rem;
            margin-bottom: 1rem;
        }
        
        .error-icon i {
            background: linear-gradient(135deg, #f56565 0%, #ed64a6 100%);
            -webkit-background-clip: text;
            background-clip: text;
            color: transparent;
        }
        
        .error-container h1 {
            color: #1f2937;
            margin-bottom: 1rem;
            font-size: 1.8rem;
        }
        
        .error-message {
            color: #6b7280;
            margin-bottom: 2rem;
            line-height: 1.6;
        }
        
        .error-actions {
            display: flex;
            gap: 1rem;
            justify-content: center;
            flex-wrap: wrap;
            margin-bottom: 2rem;
        }
        
        .home-btn, .retry-btn {
            text-decoration: none;
            padding: 0.75rem 1.5rem;
            border-radius: 12px;
            font-weight: 500;
            transition: all 0.3s ease;
            display: inline-flex;
            align-items: center;
            gap: 0.5rem;
        }
        
        .home-btn {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
        }
        
        .home-btn:hover {
            transform: translateY(-2px);
            box-shadow: 0 5px 15px rgba(102, 126, 234, 0.4);
        }
        
        .retry-btn {
            background: #f3f4f6;
            color: #4b5563;
        }
        
        .retry-btn:hover {
            background: #e5e7eb;
            transform: translateY(-2px);
        }
        
        .error-suggestions {
            background: #f9fafb;
            border-radius: 16px;
            padding: 1.5rem;
            text-align: left;
            margin-top: 1rem;
        }
        
        .error-suggestions h3 {
            font-size: 0.9rem;
            color: #4b5563;
            margin-bottom: 0.75rem;
            display: flex;
            align-items: center;
            gap: 0.5rem;
        }
        
        .error-suggestions ul {
            list-style: none;
            padding-left: 0;
        }
        
        .error-suggestions li {
            font-size: 0.85rem;
            color: #6b7280;
            margin-bottom: 0.5rem;
            display: flex;
            align-items: center;
            gap: 0.5rem;
        }
        
        .error-suggestions li i {
            font-size: 0.75rem;
            color: #10b981;
        }
        
        /* Only show technical details in development */
        .technical-details {
            display: none;
        }
        
        /* Optional: Show for localhost only (development) */
        @media only screen and (min-width: 0px) {
            /* Remove this block in production */
            .technical-details {
                display: none;
            }
        }
        
        /* For localhost development only - uncomment if needed */
        /* 
        @media only screen and (min-width: 0px) {
            .technical-details {
                display: block;
                background: #fef2f2;
                border: 1px solid #fecaca;
                border-radius: 12px;
                padding: 1rem;
                margin-top: 1.5rem;
                text-align: left;
                font-size: 0.75rem;
                font-family: monospace;
                color: #991b1b;
                overflow-x: auto;
            }
        }
        */
        
        @media (max-width: 480px) {
            .error-container {
                padding: 2rem 1.5rem;
            }
            
            .error-actions {
                flex-direction: column;
            }
            
            .home-btn, .retry-btn {
                justify-content: center;
            }
        }
    </style>
</head>
<body>

<%
    // Determine error type based on status code or exception
    int statusCode = response.getStatus();
    String friendlyMessage = "";
    String friendlySuggestion = "";
    String errorIcon = "fa-exclamation-triangle";
    
    if (statusCode == 404) {
        friendlyMessage = "Page not found";
        friendlySuggestion = "The page you're looking for doesn't exist or has been moved.";
        errorIcon = "fa-search";
    } else if (statusCode == 500) {
        friendlyMessage = "Server error";
        friendlySuggestion = "Something went wrong on our end. Please try again in a few moments.";
        errorIcon = "fa-server";
    } else if (statusCode == 400) {
        friendlyMessage = "Bad request";
        friendlySuggestion = "The request couldn't be processed. Please check your input and try again.";
        errorIcon = "fa-hand-paper";
    } else if (statusCode == 403) {
        friendlyMessage = "Access forbidden";
        friendlySuggestion = "You don't have permission to access this resource.";
        errorIcon = "fa-lock";
    } else if (statusCode == 413) {
        friendlyMessage = "File too large";
        friendlySuggestion = "The file you uploaded exceeds the maximum size limit. Please try with a smaller file.";
        errorIcon = "fa-file-upload";
    } else if (statusCode == 408 || statusCode == 504) {
        friendlyMessage = "Request timeout";
        friendlySuggestion = "The server took too long to respond. Please try again with a smaller file.";
        errorIcon = "fa-clock";
    } else {
        // Generic error - no technical details exposed
        try {
            throwable = exception;
            if (throwable != null) {
                String message = throwable.getMessage();
                if (message != null) {
                    if (message.contains("timeout") || message.contains("Timeout")) {
                        friendlyMessage = "Processing timeout";
                        friendlySuggestion = "The video took too long to process. Please try with a shorter audio file or smaller image.";
                        errorIcon = "fa-hourglass-half";
                    } else if (message.contains("memory") || message.contains("Memory")) {
                        friendlyMessage = "Out of memory";
                        friendlySuggestion = "The file is too large to process. Please try with smaller files.";
                        errorIcon = "fa-memory";
                    } else if (message.contains("FFmpeg") || message.contains("ffmpeg")) {
                        friendlyMessage = "Processing error";
                        friendlySuggestion = "Unable to process the video. Please check that your files are valid and try again.";
                        errorIcon = "fa-film";
                    } else {
                        friendlyMessage = "Something went wrong";
                        friendlySuggestion = "We encountered an unexpected error. Please try again or contact support if the problem persists.";
                        errorIcon = "fa-exclamation-triangle";
                    }
                } else {
                    friendlyMessage = "Something went wrong";
                    friendlySuggestion = "We encountered an unexpected error. Please try again.";
                    errorIcon = "fa-exclamation-triangle";
                }
            } else {
                friendlyMessage = "Something went wrong";
                friendlySuggestion = "We encountered an unexpected error. Please try again.";
                errorIcon = "fa-exclamation-triangle";
            }
        } catch (Exception e) {
            friendlyMessage = "Something went wrong";
            friendlySuggestion = "We encountered an unexpected error. Please try again.";
            errorIcon = "fa-exclamation-triangle";
        }
    }
%>

<div class="error-container">
    <div class="error-icon">
        <i class="fas <%= errorIcon %>"></i>
    </div>
    <h1><%= friendlyMessage %></h1>
    <div class="error-message">
        <p><%= friendlySuggestion %></p>
    </div>
    
    <div class="error-actions">
        <a href="javascript:history.back()" class="retry-btn">
            <i class="fas fa-arrow-left"></i> Go Back
        </a>
        <a href="index.jsp" class="home-btn">
            <i class="fas fa-home"></i> Home Page
        </a>
    </div>
    
    <div class="error-suggestions">
        <h3>
            <i class="fas fa-lightbulb"></i>
            Try these solutions:
        </h3>
        <ul>
            <li><i class="fas fa-check-circle"></i> Make sure you selected both a photo and an audio file</li>
            <li><i class="fas fa-check-circle"></i> Try using smaller files (photo under 5MB, audio under 10MB)</li>
            <li><i class="fas fa-check-circle"></i> Check your internet connection and try again</li>
            <li><i class="fas fa-check-circle"></i> Refresh the page and re-upload your files</li>
            <li><i class="fas fa-check-circle"></i> If the problem persists, <a href="contact" style="color: #667eea;">contact support</a></li>
        </ul>
    </div>
    
    <!-- Technical details - HIDDEN from users, only shown if explicitly enabled -->
    <% 
    // Only show technical details if a specific parameter is present (for debugging)
    String debug = request.getParameter("debug");
    if ("true".equals(debug) && exception != null) { 
    %>
    <div class="technical-details" style="display: block; background: #fef2f2; border: 1px solid #fecaca; border-radius: 12px; padding: 1rem; margin-top: 1.5rem; text-align: left; font-size: 0.7rem; font-family: monospace; color: #991b1b; overflow-x: auto;">
        <strong><i class="fas fa-bug"></i> Technical Reference (Support Only):</strong><br>
        Error ID: <%= System.currentTimeMillis() %><br>
        Status: <%= statusCode %><br>
        Please share this with support if needed.
    </div>
    <% } %>
</div>

</body>
</html>