<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.UUID" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Photo to Video Converter - Add Audio to Photo</title>
    
    <style>
        /* Hero Section */
        .hero {
            text-align: center;
            margin-bottom: 3rem;
            animation: fadeInDown 0.8s ease;
        }
        
        .hero h1 {
            font-size: 3rem;
            font-weight: 800;
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            -webkit-background-clip: text;
            background-clip: text;
            color: transparent;
            margin-bottom: 1rem;
        }
        
        .hero p {
            font-size: 1.125rem;
            color: #4b5563;
            max-width: 600px;
            margin: 0 auto;
        }
        
        /* Upload Sections Grid */
        .upload-grid {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
            gap: 2rem;
            margin-bottom: 2rem;
        }
        
        /* Upload Cards */
        .upload-card {
            background: white;
            border-radius: 24px;
            padding: 2rem;
            box-shadow: 0 20px 40px rgba(0,0,0,0.1);
            transition: all 0.3s ease;
            cursor: pointer;
            border: 2px dashed #e5e7eb;
            text-align: center;
            animation: fadeInUp 0.8s ease;
        }
        
        .upload-card:hover {
            transform: translateY(-5px);
            box-shadow: 0 25px 50px rgba(0,0,0,0.15);
            border-color: #667eea;
        }
        
        .upload-card.drag-over {
            border-color: #667eea;
            background: rgba(102, 126, 234, 0.05);
            transform: scale(1.02);
        }
        
        .upload-icon {
            width: 80px;
            height: 80px;
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            border-radius: 50%;
            display: flex;
            align-items: center;
            justify-content: center;
            margin: 0 auto 1rem;
            font-size: 2.5rem;
            color: white;
        }
        
        .upload-card h3 {
            font-size: 1.5rem;
            margin-bottom: 0.5rem;
            color: #1f2937;
        }
        
        .upload-card p {
            color: #6b7280;
            margin-bottom: 1rem;
        }
        
        .file-info {
            background: #f3f4f6;
            border-radius: 12px;
            padding: 0.75rem;
            margin-top: 1rem;
            font-size: 0.875rem;
            color: #4b5563;
            word-break: break-all;
        }
        
        .file-info i {
            margin-right: 0.5rem;
        }
        
        .remove-file {
            background: #fee2e2;
            color: #dc2626;
            border: none;
            padding: 0.25rem 0.75rem;
            border-radius: 999px;
            cursor: pointer;
            font-size: 0.75rem;
            margin-top: 0.5rem;
            transition: all 0.3s ease;
        }
        
        .remove-file:hover {
            background: #dc2626;
            color: white;
        }
        
        /* Hidden file input */
        .hidden-input {
            display: none;
        }
        
        /* Convert Button */
        .convert-section {
            text-align: center;
            margin: 2rem 0;
            animation: fadeInUp 1s ease;
        }
        
        .convert-btn {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
            border: none;
            padding: 1rem 3rem;
            font-size: 1.125rem;
            font-weight: 600;
            border-radius: 999px;
            cursor: pointer;
            transition: all 0.3s ease;
            box-shadow: 0 10px 25px rgba(102, 126, 234, 0.3);
        }
        
        .convert-btn:hover:not(:disabled) {
            transform: translateY(-2px);
            box-shadow: 0 15px 35px rgba(102, 126, 234, 0.4);
        }
        
        .convert-btn:disabled {
            opacity: 0.6;
            cursor: not-allowed;
            transform: none;
        }
        
        /* Progress Section */
        .progress-section {
            background: white;
            border-radius: 24px;
            padding: 2rem;
            margin-top: 2rem;
            box-shadow: 0 20px 40px rgba(0,0,0,0.1);
            display: none;
            animation: fadeInUp 0.6s ease;
        }
        
        .progress-header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 1rem;
            flex-wrap: wrap;
            gap: 1rem;
        }
        
        .progress-status {
            font-weight: 600;
            color: #667eea;
        }
        
        .progress-percent {
            font-size: 1.5rem;
            font-weight: 800;
            color: #667eea;
        }
        
        .progress-bar-container {
            background: #e5e7eb;
            border-radius: 999px;
            height: 1rem;
            overflow: hidden;
            margin-bottom: 1rem;
        }
        
        .progress-bar {
            background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
            width: 0%;
            height: 100%;
            transition: width 0.3s ease;
            position: relative;
            overflow: hidden;
        }
        
        .progress-bar::after {
            content: '';
            position: absolute;
            top: 0;
            left: 0;
            bottom: 0;
            right: 0;
            background: linear-gradient(90deg, 
                rgba(255,255,255,0.2) 0%,
                rgba(255,255,255,0.4) 50%,
                rgba(255,255,255,0.2) 100%);
            animation: shimmer 1.5s infinite;
        }
        
        @keyframes shimmer {
            0% { transform: translateX(-100%); }
            100% { transform: translateX(100%); }
        }
        
        .progress-message {
            color: #6b7280;
            font-size: 0.875rem;
            text-align: center;
        }
        
        /* Download Section */
        .download-section {
            background: linear-gradient(135deg, #48bb78 0%, #38a169 100%);
            border-radius: 24px;
            padding: 2rem;
            margin-top: 2rem;
            text-align: center;
            display: none;
            animation: fadeInUp 0.6s ease;
        }
        
        .download-section h3 {
            color: white;
            margin-bottom: 1rem;
        }
        
        .download-btn {
            background: white;
            color: #38a169;
            border: none;
            padding: 1rem 2rem;
            font-size: 1.125rem;
            font-weight: 600;
            border-radius: 999px;
            cursor: pointer;
            transition: all 0.3s ease;
            display: inline-flex;
            align-items: center;
            gap: 0.75rem;
        }
        
        .download-btn:hover {
            transform: translateY(-2px);
            box-shadow: 0 10px 25px rgba(0,0,0,0.2);
        }
        
        /* Features Section */
        .features {
            margin-top: 4rem;
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
            gap: 2rem;
            animation: fadeInUp 1.2s ease;
        }
        
        .feature {
            text-align: center;
            padding: 1.5rem;
        }
        
        .feature-icon {
            width: 60px;
            height: 60px;
            background: rgba(102, 126, 234, 0.1);
            border-radius: 50%;
            display: flex;
            align-items: center;
            justify-content: center;
            margin: 0 auto 1rem;
            font-size: 1.5rem;
            color: #667eea;
        }
        
        .feature h4 {
            margin-bottom: 0.5rem;
            color: #1f2937;
        }
        
        .feature p {
            color: #6b7280;
            font-size: 0.875rem;
        }
        
        /* Animations */
        @keyframes fadeInDown {
            from {
                opacity: 0;
                transform: translateY(-20px);
            }
            to {
                opacity: 1;
                transform: translateY(0);
            }
        }
        
        @keyframes fadeInUp {
            from {
                opacity: 0;
                transform: translateY(20px);
            }
            to {
                opacity: 1;
                transform: translateY(0);
            }
        }
        
        @keyframes pulse {
            0%, 100% { transform: scale(1); }
            50% { transform: scale(1.05); }
        }
        
        /* Responsive */
        @media (max-width: 768px) {
            .hero h1 {
                font-size: 2rem;
            }
            
            .upload-grid {
                grid-template-columns: 1fr;
            }
            
            .upload-card {
                padding: 1.5rem;
            }
        }
    </style>
</head>
<body>

<%
    // Generate unique session ID for this page view
    String sessionId = session.getId();
    pageContext.setAttribute("sessionId", sessionId);
%>

<div class="hero animate__animated animate__fadeInDown">
    <h1>Add Audio to Your Photos</h1>
    <p>Transform your memories into beautiful videos with background music. Simple, fast, and completely free!</p>
</div>

<div class="upload-grid">
    <!-- Photo Upload Card -->
    <div class="upload-card" id="photoCard">
        <div class="upload-icon">
            <i class="fas fa-image"></i>
        </div>
        <h3>Upload Photo</h3>
        <p>Drag & drop or click to select</p>
        <p style="font-size: 0.75rem; color: #9ca3af;">JPEG, PNG, GIF, BMP (Max 50MB)</p>
        <div id="photoInfo" class="file-info" style="display: none;">
            <i class="fas fa-check-circle" style="color: #48bb78;"></i>
            <span id="photoName"></span>
            <div><button class="remove-file" onclick="removeFile('photo')">Remove</button></div>
        </div>
    </div>
    
    <!-- Audio Upload Card -->
    <div class="upload-card" id="audioCard">
        <div class="upload-icon">
            <i class="fas fa-music"></i>
        </div>
        <h3>Upload Audio</h3>
        <p>Drag & drop or click to select</p>
        <p style="font-size: 0.75rem; color: #9ca3af;">MP3, WAV, M4A, OGG (Max 100MB)</p>
        <div id="audioInfo" class="file-info" style="display: none;">
            <i class="fas fa-check-circle" style="color: #48bb78;"></i>
            <span id="audioName"></span>
            <div><button class="remove-file" onclick="removeFile('audio')">Remove</button></div>
        </div>
    </div>
</div>

<!-- Hidden file inputs -->
<input type="file" id="photoInput" accept="image/jpeg,image/png,image/gif,image/bmp" class="hidden-input">
<input type="file" id="audioInput" accept="audio/mpeg,audio/wav,audio/mp4,audio/ogg" class="hidden-input">

<!-- Convert Button -->
<div class="convert-section">
    <button class="convert-btn" id="convertBtn" onclick="startConversion()" disabled>
        <i class="fas fa-play"></i> Create Video
    </button>
</div>

<!-- Progress Section -->
<div class="progress-section" id="progressSection">
    <div class="progress-header">
        <span class="progress-status" id="progressStatus">Processing...</span>
        <span class="progress-percent" id="progressPercent">0%</span>
    </div>
    <div class="progress-bar-container">
        <div class="progress-bar" id="progressBar"></div>
    </div>
    <div class="progress-message" id="progressMessage">
        <i class="fas fa-spinner fa-spin"></i> Initializing...
    </div>
</div>

<!-- Download Section -->
<div class="download-section" id="downloadSection">
    <h3><i class="fas fa-tada"></i> Your Video is Ready!</h3>
    <button class="download-btn" id="downloadBtn" onclick="downloadVideo()">
        <i class="fas fa-download"></i> Download Video
    </button>
    <p style="color: white; margin-top: 1rem; font-size: 0.875rem;">
        <i class="fas fa-redo-alt"></i> Create another video by uploading new files
    </p>
</div>

<!-- Features Section -->
<div class="features">
    <div class="feature">
        <div class="feature-icon">
            <i class="fas fa-bolt"></i>
        </div>
        <h4>Lightning Fast</h4>
        <p>Powered by FFmpeg for optimal performance</p>
    </div>
    <div class="feature">
        <div class="feature-icon">
            <i class="fas fa-lock"></i>
        </div>
        <h4>Secure & Private</h4>
        <p>Files are automatically deleted after processing</p>
    </div>
    <div class="feature">
        <div class="feature-icon">
            <i class="fas fa-infinity"></i>
        </div>
        <h4>No Limits</h4>
        <p>Unlimited conversions with no watermarks</p>
    </div>
</div>

<script>
    let currentRequestId = null;
    let pollingInterval = null;
    let photoFile = null;
    let audioFile = null;
    
    // Setup drag and drop
    function setupDragAndDrop(cardId, inputId, type) {
        const card = document.getElementById(cardId);
        const input = document.getElementById(inputId);
        
        card.addEventListener('click', () => input.click());
        
        card.addEventListener('dragover', (e) => {
            e.preventDefault();
            card.classList.add('drag-over');
        });
        
        card.addEventListener('dragleave', () => {
            card.classList.remove('drag-over');
        });
        
        card.addEventListener('drop', (e) => {
            e.preventDefault();
            card.classList.remove('drag-over');
            const files = e.dataTransfer.files;
            if (files.length > 0) {
                handleFile(files[0], type);
            }
        });
        
        input.addEventListener('change', (e) => {
            if (e.target.files.length > 0) {
                handleFile(e.target.files[0], type);
            }
        });
    }
    
    // Handle file selection
    function handleFile(file, type) {
        const maxSizes = {
            photo: 50 * 1024 * 1024,
            audio: 100 * 1024 * 1024
        };
        
        const validTypes = {
            photo: ['image/jpeg', 'image/png', 'image/gif', 'image/bmp'],
            audio: ['audio/mpeg', 'audio/wav', 'audio/mp4', 'audio/ogg']
        };
        
        if (file.size > maxSizes[type]) {
            showToast(`File too large! Maximum ${maxSizes[type] / (1024*1024)}MB`, 'error');
            return;
        }
        
        if (!validTypes[type].includes(file.type)) {
            showToast(`Invalid file type for ${type}!`, 'error');
            return;
        }
        
        if (type === 'photo') {
            photoFile = file;
            document.getElementById('photoName').innerHTML = `<i class="fas fa-image"></i> ${file.name} (${formatBytes(file.size)})`;
            document.getElementById('photoInfo').style.display = 'block';
            document.getElementById('photoCard').style.borderColor = '#48bb78';
        } else {
            audioFile = file;
            document.getElementById('audioName').innerHTML = `<i class="fas fa-music"></i> ${file.name} (${formatBytes(file.size)})`;
            document.getElementById('audioInfo').style.display = 'block';
            document.getElementById('audioCard').style.borderColor = '#48bb78';
        }
        
        checkReadyToConvert();
    }
    
    // Remove file
    function removeFile(type) {
        if (type === 'photo') {
            photoFile = null;
            document.getElementById('photoInfo').style.display = 'none';
            document.getElementById('photoInput').value = '';
            document.getElementById('photoCard').style.borderColor = '#e5e7eb';
        } else {
            audioFile = null;
            document.getElementById('audioInfo').style.display = 'none';
            document.getElementById('audioInput').value = '';
            document.getElementById('audioCard').style.borderColor = '#e5e7eb';
        }
        
        checkReadyToConvert();
        
        // Reset UI if both files removed
        if (!photoFile && !audioFile) {
            resetUI();
        }
    }
    
    // Check if ready to convert
    function checkReadyToConvert() {
        const convertBtn = document.getElementById('convertBtn');
        if (photoFile && audioFile) {
            convertBtn.disabled = false;
            convertBtn.style.animation = 'pulse 2s infinite';
        } else {
            convertBtn.disabled = true;
            convertBtn.style.animation = 'none';
        }
    }
    
    // Format bytes
    function formatBytes(bytes) {
        if (bytes === 0) return '0 Bytes';
        const k = 1024;
        const sizes = ['Bytes', 'KB', 'MB', 'GB'];
        const i = Math.floor(Math.log(bytes) / Math.log(k));
        return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i];
    }
    
    // Start conversion
    async function startConversion() {
        if (!photoFile || !audioFile) {
            showToast('Please select both photo and audio files!', 'error');
            return;
        }
        
        resetUI();
        showProgress();
        
        const formData = new FormData();
        formData.append('photo', photoFile);
        formData.append('audio', audioFile);
        
        try {
            const response = await fetch('/photo-to-video/api/upload', {
                method: 'POST',
                body: formData
            });
            
            const data = await response.json();
            
            if (data.success) {
                currentRequestId = data.data.requestId;
                showToast('Files uploaded successfully! Processing started.', 'success');
                startPolling();
            } else {
                throw new Error(data.error || 'Upload failed');
            }
        } catch (error) {
            showToast('Upload failed: ' + error.message, 'error');
            hideProgress();
        }
    }
    
    // Start polling for status
    function startPolling() {
        if (pollingInterval) clearInterval(pollingInterval);
        
        pollingInterval = setInterval(async () => {
            try {
                const response = await fetch(`/photo-to-video/api/status?requestId=${currentRequestId}`);
                const data = await response.json();
                
                if (data.success) {
                    const status = data.data.status;
                    const progress = data.data.progress;
                    
                    updateProgress(progress, status, data.data.statusDisplay);
                    
                    if (status === 'COMPLETED') {
                        clearInterval(pollingInterval);
                        pollingInterval = null;
                        showDownload(data.data.downloadUrl, data.data.filename);
                    } else if (status === 'FAILED') {
                        clearInterval(pollingInterval);
                        pollingInterval = null;
                        showToast('Processing failed: ' + (data.data.errorMessage || 'Unknown error'), 'error');
                        hideProgress();
                    }
                }
            } catch (error) {
                console.error('Polling error:', error);
            }
        }, 2000);
    }
    
    // Update progress UI
    function updateProgress(progress, status, statusDisplay) {
        const progressPercent = Math.round(progress);
        document.getElementById('progressBar').style.width = `${progressPercent}%`;
        document.getElementById('progressPercent').textContent = `${progressPercent}%`;
        document.getElementById('progressStatus').textContent = statusDisplay;
        
        const messages = {
            'PENDING': 'Preparing files...',
            'UPLOADING': 'Uploading files...',
            'PROCESSING': 'Creating your video with FFmpeg...',
            'COMPLETED': 'Processing complete!'
        };
        
        const message = messages[status] || 'Processing...';
        document.getElementById('progressMessage').innerHTML = `<i class="fas fa-spinner fa-spin"></i> ${message}`;
        
        if (status === 'PROCESSING') {
            document.getElementById('progressMessage').innerHTML = `<i class="fas fa-film"></i> ${message} (${progressPercent}%)`;
        }
    }
    
    // Show download section
    function showDownload(downloadUrl, filename) {
        document.getElementById('progressSection').style.display = 'none';
        document.getElementById('downloadSection').style.display = 'block';
        document.getElementById('downloadBtn').setAttribute('data-url', downloadUrl);
        document.getElementById('downloadBtn').setAttribute('data-filename', filename);
        
        showToast('Video created successfully! Click download to save.', 'success');
    }
    
    // Download video
    function downloadVideo() {
        const downloadUrl = document.getElementById('downloadBtn').getAttribute('data-url');
        if (downloadUrl) {
            window.location.href = downloadUrl;
        }
    }
    
    // Show progress section
    function showProgress() {
        document.getElementById('progressSection').style.display = 'block';
        document.getElementById('downloadSection').style.display = 'none';
        document.getElementById('convertBtn').disabled = true;
        updateProgress(0, 'PENDING', 'Pending');
    }
    
    // Hide progress section
    function hideProgress() {
        document.getElementById('progressSection').style.display = 'none';
        document.getElementById('convertBtn').disabled = false;
    }
    
    // Reset UI
    function resetUI() {
        if (pollingInterval) {
            clearInterval(pollingInterval);
            pollingInterval = null;
        }
        
        currentRequestId = null;
        document.getElementById('progressSection').style.display = 'none';
        document.getElementById('downloadSection').style.display = 'none';
    }
    
    // Initialize drag and drop
    setupDragAndDrop('photoCard', 'photoInput', 'photo');
    setupDragAndDrop('audioCard', 'audioInput', 'audio');
    
    // Check for existing session on page load
    window.addEventListener('load', () => {
        // Optional: Check for existing processing job
        console.log('PhotoToVideo ready! Drag and drop your files.');
    });
</script>

</body>
</html>