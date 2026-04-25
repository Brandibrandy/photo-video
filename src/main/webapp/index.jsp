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
            padding: 20px;
        }
        
        .container {
            max-width: 1200px;
            margin: 0 auto;
            background: white;
            border-radius: 24px;
            padding: 40px;
            box-shadow: 0 20px 60px rgba(0,0,0,0.3);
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
        }
        
        .upload-card:hover {
            border-color: #667eea;
            background: #f8f9ff;
        }
        
        .upload-card.drag-over {
            border-color: #667eea;
            background: #e8ebff;
            transform: scale(1.02);
        }
        
        .upload-icon {
            font-size: 48px;
            color: #667eea;
            margin-bottom: 20px;
        }
        
        .upload-card h3 {
            margin-bottom: 10px;
            color: #333;
        }
        
        .upload-card p {
            color: #666;
            font-size: 14px;
        }
        
        .file-info {
            margin-top: 15px;
            padding: 10px;
            background: #f0f0f0;
            border-radius: 8px;
            font-size: 14px;
            display: none;
        }
        
        .file-info.show {
            display: block;
        }
        
        .file-name {
            word-break: break-all;
        }
        
        .file-name i {
            color: #28a745;
            margin-right: 5px;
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
        }
        
        .remove-file:hover {
            background: #c82333;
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
            transition: transform 0.2s;
            margin-bottom: 20px;
        }
        
        .convert-btn:hover:not(:disabled) {
            transform: translateY(-2px);
        }
        
        .convert-btn:disabled {
            opacity: 0.5;
            cursor: not-allowed;
        }
        
        .progress-section {
            display: none;
            margin-top: 30px;
            padding: 20px;
            background: #f8f9fa;
            border-radius: 12px;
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
        }
        
        .progress-fill {
            width: 0%;
            height: 100%;
            background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
            transition: width 0.3s;
            display: flex;
            align-items: center;
            justify-content: center;
            color: white;
            font-size: 14px;
            font-weight: bold;
        }
        
        .download-section {
            display: none;
            text-align: center;
            margin-top: 30px;
            padding: 20px;
            background: #d4edda;
            border-radius: 12px;
        }
        
        .download-section.show {
            display: block;
        }
        
        .download-btn {
            display: inline-block;
            padding: 12px 30px;
            background: #28a745;
            color: white;
            text-decoration: none;
            border-radius: 8px;
            margin-top: 10px;
            transition: transform 0.2s;
        }
        
        .download-btn:hover {
            transform: translateY(-2px);
            background: #218838;
        }
        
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
        }
        
        .toast.show {
            display: block;
            animation: slideIn 0.3s ease;
        }
        
        .toast.success {
            border-left: 4px solid #28a745;
        }
        
        .toast.error {
            border-left: 4px solid #dc3545;
        }
        
        @keyframes slideIn {
            from {
                transform: translateX(100%);
                opacity: 0;
            }
            to {
                transform: translateX(0);
                opacity: 1;
            }
        }
        
        @media (max-width: 768px) {
            .upload-grid {
                grid-template-columns: 1fr;
            }
            
            .container {
                padding: 20px;
            }
            
            h1 {
                font-size: 1.8rem;
            }
        }
    </style>
</head>
<body>
    <div class="container">
        <h1>🎬 Photo to Video Converter</h1>
        <p class="subtitle">Add audio to your photos and create beautiful videos instantly!</p>
        
        <div class="upload-grid">
            <!-- Photo Upload Card -->
            <div class="upload-card" id="photoCard">
                <div class="upload-icon">
                    <i class="fas fa-image"></i>
                </div>
                <h3>Upload Photo</h3>
                <p>Click or drag & drop (JPEG, PNG, GIF, BMP, Max 50MB)</p>
                <div class="file-info" id="photoInfo">
                    <div class="file-name"></div>
                    <button class="remove-file" onclick="removePhoto()" style="display:none;">Remove</button>
                </div>
            </div>
            
            <!-- Audio Upload Card -->
            <div class="upload-card" id="audioCard">
                <div class="upload-icon">
                    <i class="fas fa-music"></i>
                </div>
                <h3>Upload Audio</h3>
                <p>Click or drag & drop (MP3, WAV, M4A, OGG, Max 100MB)</p>
                <div class="file-info" id="audioInfo">
                    <div class="file-name"></div>
                    <button class="remove-file" onclick="removeAudio()" style="display:none;">Remove</button>
                </div>
            </div>
        </div>
        
        <button class="convert-btn" id="convertBtn" disabled>🎵 Create Video</button>
        
        <div class="progress-section" id="progressSection">
            <h3>Processing Your Video...</h3>
            <div class="progress-bar">
                <div class="progress-fill" id="progressFill">0%</div>
            </div>
            <p id="progressMessage" style="text-align: center; margin-top: 10px;"></p>
        </div>
        
        <div class="download-section" id="downloadSection">
            <h3>✅ Video Created Successfully!</h3>
            <a href="#" class="download-btn" id="downloadBtn">
                <i class="fas fa-download"></i> Download Video
            </a>
            <p style="margin-top: 10px; font-size: 14px;">Click the button above to save your video</p>
        </div>
    </div>
    
    <div class="toast" id="toast"></div>
    
    <input type="file" id="photoInput" accept="image/jpeg,image/png,image/gif,image/bmp" style="display:none">
    <input type="file" id="audioInput" accept="audio/mpeg,audio/wav,audio/mp4,audio/ogg" style="display:none">
    
    <script>
        let photoFile = null;
        let audioFile = null;
        let currentRequestId = null;
        let pollingInterval = null;
        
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
        const toast = document.getElementById('toast');
        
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
            } else {
                audioFile = file;
                audioFileName.innerHTML = '<i class="fas fa-check-circle"></i> ' + file.name + ' (' + formatBytes(file.size) + ')';
                audioInfo.classList.add('show');
                audioRemoveBtn.style.display = 'inline-block';
                audioCard.style.borderColor = '#28a745';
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
            checkReadyToConvert();
            resetUI();
        }
        
        function removeAudio() {
            audioFile = null;
            audioInfo.classList.remove('show');
            audioFileName.innerHTML = '';
            audioRemoveBtn.style.display = 'none';
            audioInput.value = '';
            audioCard.style.borderColor = '#ddd';
            checkReadyToConvert();
            resetUI();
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
        }
        
        function resetUI() {
            if (pollingInterval) {
                clearInterval(pollingInterval);
                pollingInterval = null;
            }
            currentRequestId = null;
            progressSection.classList.remove('show');
            downloadSection.classList.remove('show');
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
            progressMessage.textContent = 'Uploading files...';
            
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
                        const progress = data.data.progress || 0;
                        const status = data.data.status;
                        
                        progressFill.style.width = progress + '%';
                        progressFill.textContent = Math.round(progress) + '%';
                        
                        if (status === 'PROCESSING') {
                            progressMessage.textContent = 'Converting your video with FFmpeg...';
                        } else if (status === 'COMPLETED') {
                            clearInterval(pollingInterval);
                            pollingInterval = null;
                            progressMessage.textContent = 'Complete!';
                            showToast('Video created successfully!', 'success');
                            
                            setTimeout(function() {
                                downloadBtn.href = '/api/download?requestId=' + currentRequestId;
                                progressSection.classList.remove('show');
                                downloadSection.classList.add('show');
                                convertBtn.disabled = false;
                            }, 1000);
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
                }
            }, 2000);
        }
    </script>
</body>
</html>