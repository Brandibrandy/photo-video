<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <title>FAQ - PhotoToVideo</title>
    <style>
        .faq-container {
            max-width: 800px;
            margin: 0 auto;
        }
        
        .faq-item {
            background: white;
            border-radius: 16px;
            margin-bottom: 1rem;
            overflow: hidden;
            box-shadow: 0 4px 6px rgba(0,0,0,0.1);
            transition: all 0.3s ease;
        }
        
        .faq-question {
            padding: 1.25rem;
            cursor: pointer;
            display: flex;
            justify-content: space-between;
            align-items: center;
            font-weight: 600;
            color: #1f2937;
            transition: background 0.3s ease;
        }
        
        .faq-question:hover {
            background: #f9fafb;
        }
        
        .faq-question i {
            transition: transform 0.3s ease;
        }
        
        .faq-item.active .faq-question i {
            transform: rotate(180deg);
        }
        
        .faq-answer {
            max-height: 0;
            overflow: hidden;
            transition: max-height 0.3s ease;
            padding: 0 1.25rem;
            color: #6b7280;
            line-height: 1.6;
        }
        
        .faq-item.active .faq-answer {
            max-height: 500px;
            padding: 0 1.25rem 1.25rem;
        }
    </style>
</head>
<body>

<div class="faq-container">
    <div class="hero" style="margin-bottom: 2rem;">
        <h1>Frequently Asked Questions</h1>
        <p>Find answers to common questions about our service</p>
    </div>
    
    <div class="faq-item">
        <div class="faq-question" onclick="toggleFaq(this)">
            What file formats are supported?
            <i class="fas fa-chevron-down"></i>
        </div>
        <div class="faq-answer">
            <p><strong>Photo formats:</strong> JPEG, PNG, GIF, BMP (up to 50MB)</p>
            <p><strong>Audio formats:</strong> MP3, WAV, M4A, OGG (up to 100MB)</p>
            <p><strong>Output format:</strong> MP4 video with H.264/AAC encoding</p>
        </div>
    </div>
    
    <div class="faq-item">
        <div class="faq-question" onclick="toggleFaq(this)">
            How long does processing take?
            <i class="fas fa-chevron-down"></i>
        </div>
        <div class="faq-answer">
            Processing time depends on your file sizes and audio length. Typically, videos are ready within 30 seconds to 2 minutes. Longer audio tracks may take additional time.
        </div>
    </div>
    
    <div class="faq-item">
        <div class="faq-question" onclick="toggleFaq(this)">
            Is my data secure?
            <i class="fas fa-chevron-down"></i>
        </div>
        <div class="faq-answer">
            Yes! All files are automatically deleted from our servers after 24 hours. We use secure connections and never store your files permanently or share them with third parties.
        </div>
    </div>
    
    <div class="faq-item">
        <div class="faq-question" onclick="toggleFaq(this)">
            What video resolution will I get?
            <i class="fas fa-chevron-down"></i>
        </div>
        <div class="faq-answer">
            We create videos in 1280x720 (HD) resolution while maintaining your photo's aspect ratio. Black bars are added if necessary to preserve the original image proportions.
        </div>
    </div>
    
    <div class="faq-item">
        <div class="faq-question" onclick="toggleFaq(this)">
            Can I use copyrighted music?
            <i class="fas fa-chevron-down"></i>
        </div>
        <div class="faq-answer">
            You are responsible for ensuring you have the rights to use any audio you upload. We recommend using royalty-free music or your own original content to avoid copyright issues.
        </div>
    </div>
    
    <div class="faq-item">
        <div class="faq-question" onclick="toggleFaq(this)">
            Is there a file size limit?
            <i class="fas fa-chevron-down"></i>
        </div>
        <div class="faq-answer">
            Photos are limited to 50MB, audio files to 100MB. Audio duration is capped at 1 hour (3600 seconds). These limits ensure optimal performance for all users.
        </div>
    </div>
    
    <div class="faq-item">
        <div class="faq-question" onclick="toggleFaq(this)">
            Can I use this on mobile devices?
            <i class="fas fa-chevron-down"></i>
        </div>
        <div class="faq-answer">
            Absolutely! Our website is fully responsive and works on smartphones, tablets, and desktop computers. You can upload files directly from your mobile device's gallery.
        </div>
    </div>
</div>

<script>
    function toggleFaq(element) {
        const faqItem = element.closest('.faq-item');
        faqItem.classList.toggle('active');
    }
</script>

</body>
</html>