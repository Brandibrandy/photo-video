<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true"%>
<!DOCTYPE html>
<html>
<head>
    <title>Error - PhotoToVideo</title>
    <style>
        .error-container {
            text-align: center;
            max-width: 600px;
            margin: 2rem auto;
            background: white;
            border-radius: 24px;
            padding: 3rem;
            box-shadow: 0 20px 40px rgba(0,0,0,0.1);
            animation: fadeInUp 0.8s ease;
        }
        
        .error-icon {
            font-size: 5rem;
            color: #f56565;
            margin-bottom: 1rem;
        }
        
        .error-container h1 {
            color: #1f2937;
            margin-bottom: 1rem;
        }
        
        .error-container p {
            color: #6b7280;
            margin-bottom: 2rem;
        }
        
        .home-btn {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
            text-decoration: none;
            padding: 0.75rem 2rem;
            border-radius: 999px;
            display: inline-block;
            transition: transform 0.3s ease;
        }
        
        .home-btn:hover {
            transform: translateY(-2px);
        }
        
        .error-details {
            background: #f9fafb;
            padding: 1rem;
            border-radius: 12px;
            margin-top: 2rem;
            text-align: left;
            font-family: monospace;
            font-size: 0.875rem;
            overflow-x: auto;
        }
    </style>
</head>
<body>

<div class="error-container">
    <div class="error-icon">
        <i class="fas fa-exclamation-triangle"></i>
    </div>
    <h1>Oops! Something went wrong</h1>
    <p>We're sorry, but an error occurred while processing your request.</p>
    
    <a href="index.jsp" class="home-btn">
        <i class="fas fa-home"></i> Return to Home
    </a>
    
    <% if (exception != null) { %>
    <div class="error-details">
        <strong>Error Details:</strong><br>
        <%= exception.getMessage() %>
    </div>
    <% } %>
</div>

</body>
</html>