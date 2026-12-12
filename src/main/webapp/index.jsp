<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Photo to Video Converter - Add Audio to Photo</title>
    
    <!-- Font Awesome -->
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    
    <!-- Google Fonts -->
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700;800&display=swap" rel="stylesheet">
    
    <!-- Animate.css -->
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/animate.css/4.1.1/animate.min.css">
    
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
        }
        
        /* Navbar Styles */
        .navbar {
            background: rgba(255, 255, 255, 0.98);
            backdrop-filter: blur(10px);
            box-shadow: 0 4px 20px rgba(0,0,0,0.1);
            position: sticky;
            top: 0;
            z-index: 1000;
            padding: 1rem 2rem;
        }
        
        .nav-container {
            max-width: 1200px;
            margin: 0 auto;
            display: flex;
            justify-content: space-between;
            align-items: center;
            flex-wrap: wrap;
            gap: 1rem;
        }
        
        .logo {
            display: flex;
            align-items: center;
            gap: 0.75rem;
            text-decoration: none;
            font-size: 1.5rem;
            font-weight: 800;
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            -webkit-background-clip: text;
            background-clip: text;
            color: transparent;
        }
        
        .logo i {
            font-size: 2rem;
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            -webkit-background-clip: text;
            background-clip: text;
            color: transparent;
        }
        
        .nav-links {
            display: flex;
            gap: 1.5rem;
            align-items: center;
            flex-wrap: wrap;
        }
        
        .nav-links a {
            text-decoration: none;
            color: #666;
            font-weight: 500;
            transition: all 0.3s ease;
            position: relative;
        }
        
        .nav-links a:hover {
            color: #667eea;
        }
        
        .nav-links a::after {
            content: '';
            position: absolute;
            bottom: -5px;
            left: 0;
            width: 0;
            height: 2px;
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            transition: width 0.3s ease;
        }
        
        .nav-links a:hover::after {
            width: 100%;
        }
        
        .clear-btn {
            background: linear-gradient(135deg, #f56565 0%, #ed64a6 100%);
            color: white !important;
            padding: 0.5rem 1.25rem;
            border-radius: 999px;
            transition: transform 0.3s ease !important;
        }
        
        .clear-btn:hover {
            transform: translateY(-2px);
        }
        
        .clear-btn::after {
            display: none;
        }
        
        /* Main Container */
        .container {
            max-width: 1200px;
            margin: 2rem auto;
            background: white;
            border-radius: 24px;
            padding: 40px;
            box-shadow: 0 20px 60px rgba(0,0,0,0.3);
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
        
        h1 {
            text-align: center;
            color: #333;
            margin-bottom: 10px;
            font-size: 2.5rem;
        }
        
        .subtitle {
            text-align: center;
            color: #666;
            margin-bottom: 40px;
        }
        
        .upload-grid {
            display: grid;
            grid-template-columns: 1fr 1fr;
            gap: 30px;
            margin-bottom: 30px;
        }
        
        .upload-card {
            border: 2px dashed #ddd;
            border-radius: 16px;
            padding: 40px;
            text-align: center;
            cursor: pointer;
            transition: all 0.3s ease;
            position: relative;
            overflow: hidden;
        }
        
        .upload-card::before {
            content: '';
            position: absolute;
            top: 50%;
            left: 50%;
            width: 0;
            height: 0;
            border-radius: 50%;
            background: rgba(102, 126, 234, 0.1);
            transform: translate(-50%, -50%);
            transition: width 0.6s, height 0.6s;
        }
        
        .upload-card:hover::before {
            width: 300px;
            height: 300px;
        }
        
        .upload-card:hover {
            border-color: #667eea;
            background: #f8f9ff;
            transform: translateY(-5px);
        }
        
        .upload-card.drag-over {
            border-color: #667eea;
            background: linear-gradient(135deg, rgba(102, 126, 234, 0.1), rgba(118, 75, 162, 0.1));
            transform: scale(1.02);
            animation: pulse 0.5s ease;
        }
        
        @keyframes pulse {
            0%, 100% { transform: scale(1); }
            50% { transform: scale(1.02); }
        }
        
        .upload-icon {
            font-size: 48px;
            color: #667eea;
            margin-bottom: 20px;
            transition: transform 0.3s ease;
        }
        
        .upload-card:hover .upload-icon {
            transform: scale(1.1);
        }
        
        .upload-card h3 {
            margin-bottom: 10px;
            color: #333;
        }
        
        .upload-card p {
            color: #666;
            font-size: 14px;
        }
        
        /* Image Preview Styles */
        .image-preview {
            margin: 15px auto;
            display: none;
            text-align: center;
        }
        
        .image-preview img {
            max-width: 200px;
            max-height: 150px;
            border-radius: 12px;
            box-shadow: 0 4px 12px rgba(0,0,0,0.15);
            transition: transform 0.3s ease;
        }
        
        .image-preview img:hover {
            transform: scale(1.05);
        }
        
        /* Audio Player Styles */
        .audio-player {
            margin: 15px auto;
            display: none;
            width: 100%;
            max-width: 300px;
        }
        
        .audio-player audio {
            width: 100%;
            border-radius: 8px;
            outline: none;
        }
        
        .audio-player audio::-webkit-media-controls-panel {
            background: #f0f0f0;
        }
        
        .file-info {
            margin-top: 15px;
            padding: 10px;
            background: linear-gradient(135deg, #e8f5e9, #c8e6c9);
            border-radius: 8px;
            font-size: 14px;
            display: none;
            animation: slideIn 0.3s ease;
        }
        
        @keyframes slideIn {
            from {
                opacity: 0;
                transform: translateY(-10px);
            }
            to {
                opacity: 1;
                transform: translateY(0);
            }
        }
        
        .file-info.show {
            display: block;
        }
        
        .file-name {
            word-break: break-all;
            color: #2e7d32;
        }
        
        .file-name i {
            color: #4caf50;
            margin-right: 5px;
            animation: checkmark 0.3s ease;
        }
        
        @keyframes checkmark {
            from {
                transform: scale(0);
            }
            to {
                transform: scale(1);
            }
        }
        
        .remove-file {
            margin-top: 8px;
            padding: 4px 12px;
            background: #dc3545;
            color: white;
            border: none;
            border-radius: 6px;
            cursor: pointer;
            font-size: 12px;
            transition: all 0.3s ease;
        }
        
        .remove-file:hover {
            background: #c82333;
            transform: scale(1.05);
        }
        
        .convert-btn {
            display: block;
            width: 100%;
            padding: 15px;
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
            border: none;
            border-radius: 12px;
            font-size: 18px;
            font-weight: 600;
            cursor: pointer;
            transition: all 0.3s ease;
            margin-bottom: 20px;
            position: relative;
            overflow: hidden;
        }
        
        .convert-btn::before {
            content: '';
            position: absolute;
            top: 50%;
            left: 50%;
            width: 0;
            height: 0;
            border-radius: 50%;
            background: rgba(255, 255, 255, 0.3);
            transform: translate(-50%, -50%);
            transition: width 0.6s, height 0.6s;
        }
        
        .convert-btn:hover:not(:disabled)::before {
            width: 300px;
            height: 300px;
        }
        
        .convert-btn:hover:not(:disabled) {
            transform: translateY(-2px);
            box-shadow: 0 10px 25px rgba(102, 126, 234, 0.4);
        }
        
        .convert-btn:disabled {
            opacity: 0.5;
            cursor: not-allowed;
        }
        
        /* Progress Section */
        .progress-section {
            display: none;
            margin-top: 30px;
            padding: 20px;
            background: linear-gradient(135deg, #f8f9fa, #e9ecef);
            border-radius: 12px;
            animation: fadeInUp 0.5s ease;
        }
        
        .progress-section.show {
            display: block;
        }
        
        .progress-bar {
            width: 100%;
            height: 30px;
            background: #e0e0e0;
            border-radius: 15px;
            overflow: hidden;
            margin: 10px 0;
            position: relative;
        }
        
        .progress-fill {
            width: 0%;
            height: 100%;
            background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
            transition: width 0.5s ease;
            display: flex;
            align-items: center;
            justify-content: center;
            color: white;
            font-size: 14px;
            font-weight: bold;
            position: relative;
            overflow: hidden;
        }
        
        .progress-fill::after {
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
        
        /* Uploading Animation */
        .uploading-animation {
            display: inline-block;
            width: 20px;
            height: 20px;
            margin-right: 10px;
            border: 2px solid #f3f3f3;
            border-top: 2px solid #667eea;
            border-radius: 50%;
            animation: spin 1s linear infinite;
        }
        
        @keyframes spin {
            0% { transform: rotate(0deg); }
            100% { transform: rotate(360deg); }
        }
        
        .processing-icon {
            display: inline-block;
            margin-right: 10px;
            animation: bounce 1s ease infinite;
        }
        
        @keyframes bounce {
            0%, 100% { transform: translateY(0); }
            50% { transform: translateY(-5px); }
        }
        
        .download-section {
            display: none;
            text-align: center;
            margin-top: 30px;
            padding: 20px;
            background: linear-gradient(135deg, #d4edda, #c3e6cb);
            border-radius: 12px;
            animation: fadeInUp 0.5s ease;
        }
        
        .download-section.show {
            display: block;
        }

        .video-preview {
            width: 100%;
            max-width: 720px;
            margin: 0 auto 16px;
        }

        .video-preview video {
            display: block;
            width: 100%;
            max-height: 480px;
            background: #111;
            border-radius: 12px;
        }
        
        .download-btn {
            display: inline-block;
            padding: 12px 30px;
            background: #28a745;
            color: white;
            text-decoration: none;
            border-radius: 8px;
            margin-top: 10px;
            transition: all 0.3s ease;
        }
        
        .download-btn:hover {
            transform: translateY(-2px);
            background: #218838;
            box-shadow: 0 5px 15px rgba(40, 167, 69, 0.3);
        }
        
        /* Toast Notification */
        .toast {
            position: fixed;
            bottom: 20px;
            right: 20px;
            background: white;
            padding: 15px 20px;
            border-radius: 8px;
            box-shadow: 0 4px 12px rgba(0,0,0,0.15);
            display: none;
            z-index: 1000;
            animation: slideInRight 0.3s ease;
        }
        
        @keyframes slideInRight {
            from {
                transform: translateX(100%);
                opacity: 0;
            }
            to {
                transform: translateX(0);
                opacity: 1;
            }
        }
        
        .toast.show {
            display: block;
        }
        
        .toast.success {
            border-left: 4px solid #28a745;
        }
        
        .toast.error {
            border-left: 4px solid #dc3545;
        }
        
        /* Footer */
        .footer {
            background: rgba(255, 255, 255, 0.95);
            backdrop-filter: blur(10px);
            margin-top: 3rem;
            padding: 2rem;
            text-align: center;
            border-top: 1px solid rgba(0,0,0,0.05);
        }
        
        .footer-content {
            max-width: 1200px;
            margin: 0 auto;
            display: flex;
            justify-content: space-between;
            align-items: center;
            flex-wrap: wrap;
            gap: 1rem;
        }
        
        .footer-links {
            display: flex;
            gap: 1.5rem;
        }
        
        .footer-links a {
            text-decoration: none;
            color: #666;
            transition: color 0.3s ease;
        }
        
        .footer-links a:hover {
            color: #667eea;
        }
        
        .copyright {
            color: #999;
            font-size: 0.875rem;
        }
        
        @media (max-width: 768px) {
            .upload-grid {
                grid-template-columns: 1fr;
            }
            
            .container {
                padding: 20px;
                margin: 1rem;
            }
            
            h1 {
                font-size: 1.8rem;
            }
            
            .nav-container {
                flex-direction: column;
            }
            
            .nav-links {
                justify-content: center;
            }
            
            .footer-content {
                flex-direction: column;
                text-align: center;
            }
            
            .image-preview img {
                max-width: 150px;
                max-height: 120px;
            }
            
            .audio-player {
                max-width: 250px;
            }
        }
    </style>
</head>
<body>
    <!-- Header / Navigation -->
    <nav class="navbar">
        <div class="nav-container">
            <a href="/" class="logo">
                <i class="fas fa-play-circle"></i>
                <span>PhotoToVideo</span>
            </a>
            <div class="nav-links">
                <a href="/"><i class="fas fa-home"></i> Home</a>
                <a href="/about"><i class="fas fa-info-circle"></i> About</a>
                <a href="/faq"><i class="fas fa-question-circle"></i> FAQ</a>
                <a href="/contact"><i class="fas fa-envelope"></i> Contact</a>
                <a href="javascript:void(0)" onclick="clearSession()" class="clear-btn">
                    <i class="fas fa-trash-alt"></i> Clear
                </a>
            </div>
        </div>
    </nav>
    
    <!-- Main Content -->
    <div class="container">
        <h1 class="animate__animated animate__fadeInDown">🎬 Photo to Video Converter</h1>
        <p class="subtitle animate__animated animate__fadeInUp">Add audio to your photos and create beautiful videos instantly!</p>
        
        <div class="upload-grid">
            <!-- Photo Upload Card -->
            <div class="upload-card animate__animated animate__fadeInLeft" id="photoCard">
                <div class="upload-icon">
                    <i class="fas fa-image"></i>
                </div>
                <h3>Upload Photo</h3>
                <p>Click or drag & drop (JPEG, PNG, GIF, BMP, Max 50MB)</p>
                
                <!-- Image Preview Container -->
                <div class="image-preview" id="imagePreview">
                    <img id="previewImg" alt="Image preview">
                </div>
                
                <div class="file-info" id="photoInfo">
                    <div class="file-name"></div>
                    <button class="remove-file" onclick="removePhoto()" style="display:none;">Remove</button>
                </div>
            </div>
            
            <!-- Audio Upload Card -->
            <div class="upload-card animate__animated animate__fadeInRight" id="audioCard">
                <div class="upload-icon">
                    <i class="fas fa-music"></i>
                </div>
                <h3>Upload Audio</h3>
                <p>Click or drag & drop (MP3, WAV, M4A, OGG, Max 100MB)</p>
                
                <!-- Audio Player Container -->
                <div class="audio-player" id="audioPlayer">
                    <audio id="audioPreview" controls preload="metadata">
                        <source id="audioSource" src="">
                        Your browser does not support the audio element.
                    </audio>
                </div>
                
                <div class="file-info" id="audioInfo">
                    <div class="file-name"></div>
                    <button class="remove-file" onclick="removeAudio()" style="display:none;">Remove</button>
                </div>
            </div>
        </div>
        
        <button class="convert-btn" id="convertBtn" disabled>
            <i class="fas fa-music"></i> Create Video
        </button>
        
        <!-- Progress Section with Animation -->
        <div class="progress-section" id="progressSection">
            <h3>
                <span class="processing-icon">🎬</span>
                Processing Your Video...
            </h3>
            <div class="progress-bar">
                <div class="progress-fill" id="progressFill">0%</div>
            </div>
            <p id="progressMessage" style="text-align: center; margin-top: 10px;">
                <span class="uploading-animation"></span> Initializing...
            </p>
        </div>
        
        <div class="download-section" id="downloadSection">
            <h3>✅ Video Created Successfully!</h3>
            <div class="video-preview">
                <video id="videoPreview" controls playsinline preload="metadata">
                    Your browser does not support video playback.
                </video>
            </div>
            <a href="#" class="download-btn" id="downloadBtn">
                <i class="fas fa-download"></i> Download Video
            </a>
            <p style="margin-top: 10px; font-size: 14px;">Click the button above to save your video</p>
        </div>
    </div>
    
    <!-- Footer -->
    <footer class="footer">
        <div class="footer-content">
            <div class="copyright">
                &copy; 2024 PhotoToVideo - Transform your memories
            </div>
            <div class="footer-links">
                <a href="/privacy">Privacy Policy</a>
                <a href="/terms">Terms of Service</a>
                <a href="/contact">Support</a>
            </div>
        </div>
    </footer>
    
    <div class="toast" id="toast"></div>
    
    <input type="file" id="photoInput" accept="image/jpeg,image/png,image/gif,image/bmp" style="display:none">
    <input type="file" id="audioInput" accept="audio/mpeg,audio/wav,audio/mp4,audio/ogg" style="display:none">
    
    <script>
        let photoFile = null;
        let audioFile = null;
        let currentRequestId = null;
        let pollingInterval = null;
        
        // DOM Elements
        const photoCard = document.getElementById('photoCard');
        const audioCard = document.getElementById('audioCard');
        const photoInput = document.getElementById('photoInput');
        const audioInput = document.getElementById('audioInput');
        const photoInfo = document.getElementById('photoInfo');
        const audioInfo = document.getElementById('audioInfo');
        const photoFileName = photoInfo.querySelector('.file-name');
        const audioFileName = audioInfo.querySelector('.file-name');
        const photoRemoveBtn = photoInfo.querySelector('.remove-file');
        const audioRemoveBtn = audioInfo.querySelector('.remove-file');
        const convertBtn = document.getElementById('convertBtn');
        const progressSection = document.getElementById('progressSection');
        const progressFill = document.getElementById('progressFill');
        const progressMessage = document.getElementById('progressMessage');
        const downloadSection = document.getElementById('downloadSection');
        const downloadBtn = document.getElementById('downloadBtn');
        const videoPreview = document.getElementById('videoPreview');
        const toast = document.getElementById('toast');
        
        // New elements for preview
        const imagePreview = document.getElementById('imagePreview');
        const previewImg = document.getElementById('previewImg');
        const audioPlayer = document.getElementById('audioPlayer');
        const audioPreview = document.getElementById('audioPreview');
        const audioSource = document.getElementById('audioSource');
        
        photoCard.addEventListener('click', () => photoInput.click());
        audioCard.addEventListener('click', () => audioInput.click());
        
        setupDragAndDrop(photoCard, photoInput, 'photo');
        setupDragAndDrop(audioCard, audioInput, 'audio');
        
        photoInput.addEventListener('change', (e) => {
            if (e.target.files.length > 0) {
                handleFileSelect(e.target.files[0], 'photo');
            }
        });
        
        audioInput.addEventListener('change', (e) => {
            if (e.target.files.length > 0) {
                handleFileSelect(e.target.files[0], 'audio');
            }
        });
        
        convertBtn.addEventListener('click', startConversion);
        
        function setupDragAndDrop(card, input, type) {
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
                    handleFileSelect(files[0], type);
                }
            });
        }
        
        function handleFileSelect(file, type) {
            if (!file) return;
            
            const maxSizes = {
                photo: 50 * 1024 * 1024,
                audio: 100 * 1024 * 1024
            };
            
            const validTypes = {
                photo: ['image/jpeg', 'image/png', 'image/gif', 'image/bmp'],
                audio: ['audio/mpeg', 'audio/wav', 'audio/mp4', 'audio/ogg']
            };
            
            if (file.size > maxSizes[type]) {
                showToast('File too large! Max ' + (maxSizes[type] / (1024*1024)) + 'MB', 'error');
                return;
            }
            
            if (!validTypes[type].includes(file.type)) {
                showToast('Invalid file type for ' + type + '! Please check supported formats.', 'error');
                return;
            }
            
            if (type === 'photo') {
                photoFile = file;
                photoFileName.innerHTML = '<i class="fas fa-check-circle"></i> ' + file.name + ' (' + formatBytes(file.size) + ')';
                photoInfo.classList.add('show');
                photoRemoveBtn.style.display = 'inline-block';
                photoCard.style.borderColor = '#28a745';
                
                // Show image preview
                const reader = new FileReader();
                reader.onload = function(e) {
                    previewImg.src = e.target.result;
                    imagePreview.style.display = 'block';
                    previewImg.style.animation = 'fadeInUp 0.3s ease';
                };
                reader.readAsDataURL(file);
                
                showToast('Photo uploaded successfully!', 'success');
            } else {
                audioFile = file;
                audioFileName.innerHTML = '<i class="fas fa-check-circle"></i> ' + file.name + ' (' + formatBytes(file.size) + ')';
                audioInfo.classList.add('show');
                audioRemoveBtn.style.display = 'inline-block';
                audioCard.style.borderColor = '#28a745';
                
                // Show audio player with preview
                const audioUrl = URL.createObjectURL(file);
                audioSource.src = audioUrl;
                audioPreview.load();
                audioPlayer.style.display = 'block';
                
                showToast('Audio uploaded successfully!', 'success');
            }
            
            checkReadyToConvert();
        }
        
        function removePhoto() {
            photoFile = null;
            photoInfo.classList.remove('show');
            photoFileName.innerHTML = '';
            photoRemoveBtn.style.display = 'none';
            photoInput.value = '';
            photoCard.style.borderColor = '#ddd';
            
            // Hide image preview
            imagePreview.style.display = 'none';
            previewImg.src = '';
            
            checkReadyToConvert();
            resetUI();
            showToast('Photo removed', 'info');
        }
        
        function removeAudio() {
            audioFile = null;
            audioInfo.classList.remove('show');
            audioFileName.innerHTML = '';
            audioRemoveBtn.style.display = 'none';
            audioInput.value = '';
            audioCard.style.borderColor = '#ddd';
            
            // Hide audio player and revoke URL
            audioPlayer.style.display = 'none';
            if (audioSource.src) {
                URL.revokeObjectURL(audioSource.src);
                audioSource.src = '';
            }
            audioPreview.load();
            
            checkReadyToConvert();
            resetUI();
            showToast('Audio removed', 'info');
        }
        
        function formatBytes(bytes) {
            if (bytes === 0) return '0 Bytes';
            const k = 1024;
            const sizes = ['Bytes', 'KB', 'MB', 'GB'];
            const i = Math.floor(Math.log(bytes) / Math.log(k));
            return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i];
        }
        
        function checkReadyToConvert() {
            convertBtn.disabled = !(photoFile && audioFile);
            if (photoFile && audioFile) {
                convertBtn.style.animation = 'pulse 2s infinite';
            } else {
                convertBtn.style.animation = 'none';
            }
        }
        
        function resetUI() {
            if (pollingInterval) {
                clearInterval(pollingInterval);
                pollingInterval = null;
            }
            currentRequestId = null;
            progressSection.classList.remove('show');
            downloadSection.classList.remove('show');
            videoPreview.pause();
            videoPreview.removeAttribute('src');
            videoPreview.load();
            downloadBtn.removeAttribute('href');
        }
        
        function showToast(message, type) {
            toast.textContent = message;
            toast.className = 'toast show ' + type;
            setTimeout(function() {
                toast.classList.remove('show');
            }, 3000);
        }
        
        async function startConversion() {
            if (!photoFile || !audioFile) {
                showToast('Please select both photo and audio files!', 'error');
                return;
            }
            
            const formData = new FormData();
            formData.append('photo', photoFile);
            formData.append('audio', audioFile);
            
            convertBtn.disabled = true;
            progressSection.classList.add('show');
            downloadSection.classList.remove('show');
            progressFill.style.width = '0%';
            progressFill.textContent = '0%';
            progressMessage.innerHTML = '<span class="uploading-animation"></span> Uploading files...';
            
            try {
                const response = await fetch('/api/upload', {
                    method: 'POST',
                    body: formData
                });
                
                const data = await response.json();
                
                if (data.success) {
                    currentRequestId = data.data.requestId;
                    showToast('Files uploaded! Processing started...', 'success');
                    startPolling();
                } else {
                    throw new Error(data.error || 'Upload failed');
                }
            } catch (error) {
                console.error('Upload error:', error);
                showToast('Upload failed: ' + error.message, 'error');
                convertBtn.disabled = false;
                progressSection.classList.remove('show');
            }
        }
        
        function startPolling() {
            if (pollingInterval) clearInterval(pollingInterval);
            
            pollingInterval = setInterval(async function() {
                try {
                    const response = await fetch('/api/status?requestId=' + currentRequestId);
                    const data = await response.json();
                    
                    if (data.success) {
                        const progress = Math.min(100, Math.max(0, Number(data.data.progress) || 0));
                        const status = data.data.status;
                        
                        progressFill.style.width = progress + '%';
                        progressFill.textContent = Math.floor(progress) + '%';
                        
                        if (status === 'PROCESSING') {
                            progressMessage.innerHTML = '<span class="processing-icon">🎬</span> Creating video... ' + Math.floor(progress) + '% complete';
                        } else if (status === 'COMPLETED') {
                            clearInterval(pollingInterval);
                            pollingInterval = null;
                            progressFill.style.width = '100%';
                            progressFill.textContent = '100%';
                            progressMessage.innerHTML = '✅ Complete!';
                            showToast('Video created successfully!', 'success');
                            downloadBtn.href = '/api/download?requestId=' + encodeURIComponent(currentRequestId);
                            videoPreview.src = '/api/preview?requestId=' + encodeURIComponent(currentRequestId);
                            videoPreview.load();
                            progressSection.classList.remove('show');
                            downloadSection.classList.add('show');
                            convertBtn.disabled = false;
                            downloadBtn.classList.add('animate__animated', 'animate__bounceIn');
                        } else if (status === 'FAILED') {
                            clearInterval(pollingInterval);
                            pollingInterval = null;
                            showToast('Processing failed: ' + (data.data.errorMessage || 'Unknown error'), 'error');
                            progressSection.classList.remove('show');
                            convertBtn.disabled = false;
                        }
                    }
                } catch (error) {
                    console.error('Polling error:', error);
                    progressMessage.innerHTML = '<span class="processing-icon">⚠️</span> Connection issue, retrying...';
                }
            }, 2000);
        }
        
        function clearSession() {
            if (confirm('Are you sure you want to clear all uploaded files?')) {
                fetch('/api/clear', { method: 'POST' })
                    .then(response => response.json())
                    .then(data => {
                        if (data.success) {
                            showToast('Session cleared successfully!', 'success');
                            setTimeout(() => location.reload(), 1000);
                        }
                    })
                    .catch(error => console.error('Error:', error));
            }
        }
    </script>
</body>
</html>