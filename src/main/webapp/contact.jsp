<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <title>Contact Us - PhotoToVideo</title>
    <style>
        .contact-container {
            display: grid;
            grid-template-columns: 1fr 1fr;
            gap: 2rem;
            max-width: 1000px;
            margin: 0 auto;
        }
        
        .contact-info, .contact-form {
            background: white;
            border-radius: 24px;
            padding: 2rem;
            box-shadow: 0 20px 40px rgba(0,0,0,0.1);
            animation: fadeInUp 0.8s ease;
        }
        
        .contact-form h2, .contact-info h2 {
            margin-bottom: 1.5rem;
            color: #1f2937;
        }
        
        .form-group {
            margin-bottom: 1.25rem;
        }
        
        .form-group label {
            display: block;
            margin-bottom: 0.5rem;
            font-weight: 500;
            color: #4b5563;
        }
        
        .form-group input,
        .form-group textarea {
            width: 100%;
            padding: 0.75rem;
            border: 1px solid #e5e7eb;
            border-radius: 12px;
            font-family: inherit;
            transition: all 0.3s ease;
        }
        
        .form-group input:focus,
        .form-group textarea:focus {
            outline: none;
            border-color: #667eea;
            box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
        }
        
        .submit-btn {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
            border: none;
            padding: 0.75rem 1.5rem;
            border-radius: 999px;
            cursor: pointer;
            font-weight: 600;
            width: 100%;
            transition: transform 0.3s ease;
        }
        
        .submit-btn:hover {
            transform: translateY(-2px);
        }
        
        .info-item {
            display: flex;
            align-items: center;
            gap: 1rem;
            margin-bottom: 1.5rem;
            padding: 1rem;
            background: #f9fafb;
            border-radius: 12px;
        }
        
        .info-icon {
            width: 40px;
            height: 40px;
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            border-radius: 50%;
            display: flex;
            align-items: center;
            justify-content: center;
            color: white;
        }
        
        @media (max-width: 768px) {
            .contact-container {
                grid-template-columns: 1fr;
            }
        }
    </style>
</head>
<body>

<div class="hero" style="margin-bottom: 2rem;">
    <h1>Get in Touch</h1>
    <p>We'd love to hear from you! Send us a message and we'll respond within 24 hours.</p>
</div>

<div class="contact-container">
    <div class="contact-info">
        <h2><i class="fas fa-address-card"></i> Contact Information</h2>
        
        <div class="info-item">
            <div class="info-icon">
                <i class="fas fa-envelope"></i>
            </div>
            <div>
                <strong>Email</strong><br>
                <a href="mailto:support@phototovideo.com">support@phototovideo.com</a>
            </div>
        </div>
        
        <div class="info-item">
            <div class="info-icon">
                <i class="fab fa-twitter"></i>
            </div>
            <div>
                <strong>Twitter</strong><br>
                <a href="#">@phototovideo</a>
            </div>
        </div>
        
        <div class="info-item">
            <div class="info-icon">
                <i class="fab fa-github"></i>
            </div>
            <div>
                <strong>GitHub</strong><br>
                <a href="#">github.com/phototovideo</a>
            </div>
        </div>
        
        <div class="info-item">
            <div class="info-icon">
                <i class="fas fa-clock"></i>
            </div>
            <div>
                <strong>Support Hours</strong><br>
                Monday - Friday: 9AM - 6PM EST
            </div>
        </div>
    </div>
    
    <div class="contact-form">
        <h2><i class="fas fa-paper-plane"></i> Send us a Message</h2>
        
        <form id="contactForm" onsubmit="submitForm(event)">
            <div class="form-group">
                <label for="name">Your Name</label>
                <input type="text" id="name" required placeholder="John Doe">
            </div>
            
            <div class="form-group">
                <label for="email">Email Address</label>
                <input type="email" id="email" required placeholder="john@example.com">
            </div>
            
            <div class="form-group">
                <label for="subject">Subject</label>
                <input type="text" id="subject" required placeholder="Question about...">
            </div>
            
            <div class="form-group">
                <label for="message">Message</label>
                <textarea id="message" rows="5" required placeholder="How can we help you?"></textarea>
            </div>
            
            <button type="submit" class="submit-btn">
                <i class="fas fa-paper-plane"></i> Send Message
            </button>
        </form>
    </div>
</div>

<script>
    function submitForm(event) {
        event.preventDefault();
        showToast('Thank you for your message! We\'ll respond within 24 hours.', 'success');
        document.getElementById('contactForm').reset();
    }
</script>

</body>
</html>