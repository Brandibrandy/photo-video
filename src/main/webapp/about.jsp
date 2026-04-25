<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <title>About Us - PhotoToVideo</title>
    <style>
        .about-container {
            max-width: 800px;
            margin: 0 auto;
            background: white;
            border-radius: 24px;
            padding: 2rem;
            box-shadow: 0 20px 40px rgba(0,0,0,0.1);
            animation: fadeInUp 0.8s ease;
        }
        
        .about-container h1 {
            color: #1f2937;
            margin-bottom: 1rem;
        }
        
        .about-container h2 {
            color: #4b5563;
            margin: 1.5rem 0 1rem;
        }
        
        .about-container p {
            color: #6b7280;
            line-height: 1.6;
            margin-bottom: 1rem;
        }
        
        .tech-stack {
            display: flex;
            flex-wrap: wrap;
            gap: 1rem;
            margin: 1.5rem 0;
        }
        
        .tech-badge {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
            padding: 0.5rem 1rem;
            border-radius: 999px;
            font-size: 0.875rem;
        }
    </style>
</head>
<body>

<div class="about-container">
    <h1><i class="fas fa-info-circle"></i> About PhotoToVideo</h1>
    
    <p>PhotoToVideo is a powerful, free online tool that lets you combine your favorite photos with audio tracks to create beautiful videos. Whether you're creating memories from vacation photos, making a slideshow for an event, or adding background music to an image, our tool makes it simple and fast.</p>
    
    <h2>Our Mission</h2>
    <p>We believe that creating engaging video content should be accessible to everyone. No expensive software, no complex editing skills required. Just upload, click, and download your professional-looking video.</p>
    
    <h2>How It Works</h2>
    <p>Our platform uses FFmpeg, the industry-standard multimedia framework, to process your files efficiently. The photo is looped to match the audio duration, and both are encoded into a high-quality MP4 video file.</p>
    
    <h2>Technology Stack</h2>
    <div class="tech-stack">
        <span class="tech-badge">Java 11+</span>
        <span class="tech-badge">Servlets</span>
        <span class="tech-badge">JSP</span>
        <span class="tech-badge">FFmpeg</span>
        <span class="tech-badge">HTML5/CSS3</span>
        <span class="tech-badge">JavaScript ES6</span>
    </div>
    
    <h2>Privacy & Security</h2>
    <p>Your privacy is important to us. All uploaded files are automatically deleted from our servers within 24 hours. We never share your files with third parties or use them for any purpose other than processing your requested conversion.</p>
    
    <h2>Support</h2>
    <p>Need help? Check out our <a href="faq.jsp">FAQ page</a> or <a href="contact.jsp">contact our support team</a>. We're here to help!</p>
</div>

</body>
</html>