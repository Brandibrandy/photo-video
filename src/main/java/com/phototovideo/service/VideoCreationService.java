package com.phototovideo.service;

import com.phototovideo.model.MediaRequest;
import com.phototovideo.util.FFmpegUtil;
import com.phototovideo.util.FileUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Service for video creation using FFmpeg - OPTIMIZED for performance
 */
public class VideoCreationService {
    private static final Logger logger = LoggerFactory.getLogger(VideoCreationService.class);
    
    // In-memory job storage
    private static final ConcurrentHashMap<String, MediaRequest> jobStore = new ConcurrentHashMap<>();
    
    // Single thread executor to prevent resource exhaustion
    private static final ExecutorService executorService = Executors.newSingleThreadExecutor();
    
    // Default video dimensions (optimized for performance)
    private static final int DEFAULT_VIDEO_WIDTH = 1920;
    private static final int DEFAULT_VIDEO_HEIGHT = 1080;
    
    /**
     * Submit a new video creation job
     */
    public CompletableFuture<MediaRequest> submitJob(MediaRequest request) {
        request.setStatus(MediaRequest.RequestStatus.PENDING);
        jobStore.put(request.getRequestId(), request);
        
        return CompletableFuture.supplyAsync(() -> {
            try {
                return processVideo(request);
            } catch (Exception e) {
                logger.error("Video processing failed for request: {}", request.getRequestId(), e);
                request.setErrorMessage("Processing failed: " + e.getMessage());
                request.setStatus(MediaRequest.RequestStatus.FAILED);
                jobStore.put(request.getRequestId(), request);
                return request;
            }
        }, executorService);
    }
    
    /**
     * Process video creation
     */
    private MediaRequest processVideo(MediaRequest request) throws Exception {
        request.setStatus(MediaRequest.RequestStatus.PROCESSING);
        request.setProgress(5.0);
        jobStore.put(request.getRequestId(), request);
        
        // Get files
        File photoFile = new File(request.getPhotoPath());
        File audioFile = new File(request.getAudioPath());
        
        // Validate files exist
        if (!photoFile.exists() || !audioFile.exists()) {
            throw new IOException("Input files not found");
        }
        
        request.setProgress(10.0);
        jobStore.put(request.getRequestId(), request);
        
        // Create output file
        File outputFile = new File(request.getOutputPath());
        File outputDir = outputFile.getParentFile();
        if (!outputDir.exists()) {
            outputDir.mkdirs();
        }
        
        request.setProgress(15.0);
        jobStore.put(request.getRequestId(), request);
        
        // Get audio duration for progress tracking
        long totalDuration = 0;
        try {
            totalDuration = FFmpegUtil.getAudioDuration(audioFile);
            logger.info("Audio duration: {} seconds", totalDuration);
        } catch (Exception e) {
            logger.warn("Could not detect audio duration, using default", e);
            totalDuration = 30;
        }
        
        final long finalDuration = totalDuration;
        request.setAudioDurationSeconds(finalDuration);
        request.setProgress(20.0);
        jobStore.put(request.getRequestId(), request);
        
        // Create progress callback
        FFmpegUtil.ProgressCallback callback = (progressPercent) -> {
            // progressPercent is already 0-100 from the two-step process
            double progress = 20.0 + (progressPercent / 100.0) * 70.0;
            request.setProgress(Math.min(progress, 95.0));
            jobStore.put(request.getRequestId(), request);
        };
        
        request.setProgress(25.0);
        jobStore.put(request.getRequestId(), request);
        
        // Make final copies for lambda
        final File finalPhotoFile = photoFile;
        final File finalAudioFile = audioFile;
        final File finalOutputFile = outputFile;
        final int videoWidth = request.getVideoWidth();
        final int videoHeight = request.getVideoHeight();
        
        // Use the main createVideo method (not createVideoReliable)
        boolean success = false;
        
        try {
            // Call the main createVideo method with callback
            success = FFmpegUtil.createVideo(
                finalPhotoFile,
                finalAudioFile,
                finalOutputFile,
                videoWidth,
                videoHeight,
                callback
            );
            
        } catch (Exception e) {
            logger.error("FFmpeg execution error", e);
            throw new IOException("FFmpeg processing error: " + e.getMessage());
        }
        
        if (!success) {
            throw new IOException("FFmpeg failed to create video. Please try again.");
        }
        
        // Verify output file exists and has content
        if (!outputFile.exists() || outputFile.length() == 0) {
            throw new IOException("Output file is empty or missing");
        }
        
        // Verify video is playable
        try {
            FFmpegUtil.VideoInfo info = FFmpegUtil.getVideoInfo(outputFile);
            if (info.durationSeconds > 0 && info.width > 0) {
                logger.info("✓ Video verification passed: {} seconds, {}x{}, size: {} bytes", 
                           info.durationSeconds, info.width, info.height, outputFile.length());
            } else {
                logger.warn("⚠ Video has invalid duration or resolution: duration={}, {}x{}", 
                           info.durationSeconds, info.width, info.height);
            }
        } catch (Exception e) {
            logger.warn("Could not verify video: {}", e.getMessage());
        }
        
        request.setProgress(100.0);
        request.setStatus(MediaRequest.RequestStatus.COMPLETED);
        jobStore.put(request.getRequestId(), request);
        
        logger.info("✓ Video created successfully: {} ({} bytes)", 
                   request.getOutputPath(), outputFile.length());
        return request;
    }
    
    /**
     * Get job status
     */
    public MediaRequest getJobStatus(String requestId) {
        MediaRequest request = jobStore.get(requestId);
        
        // Auto-cleanup old processing jobs (stuck for more than 10 minutes)
        if (request != null && request.isProcessing()) {
            long processingTime = java.time.Duration.between(
                request.getCreatedAt(), 
                java.time.LocalDateTime.now()
            ).getSeconds();
            
            if (processingTime > 600) { // 10 minutes timeout
                logger.warn("Job {} stuck in processing for {} seconds, marking as failed", 
                           requestId, processingTime);
                request.setStatus(MediaRequest.RequestStatus.FAILED);
                request.setErrorMessage("Processing timeout - please try again");
                jobStore.put(requestId, request);
            }
        }
        
        return request;
    }
    
    /**
     * Cancel job
     */
    public boolean cancelJob(String requestId) {
        MediaRequest request = jobStore.get(requestId);
        if (request != null && request.isProcessing()) {
            request.setStatus(MediaRequest.RequestStatus.FAILED);
            request.setErrorMessage("Job cancelled by user");
            jobStore.put(requestId, request);
            logger.info("Job cancelled: {}", requestId);
            return true;
        }
        return false;
    }
    
    /**
     * Clean up old jobs
     */
    public void cleanupOldJobs(int maxAgeHours) {
        java.time.LocalDateTime cutoff = java.time.LocalDateTime.now().minusHours(maxAgeHours);
        int count = 0;
        
        for (String requestId : jobStore.keySet()) {
            MediaRequest request = jobStore.get(requestId);
            if (request != null && request.getCreatedAt().isBefore(cutoff)) {
                jobStore.remove(requestId);
                count++;
                
                // Also cleanup physical files
                try {
                    if (request.getPhotoPath() != null) {
                        new File(request.getPhotoPath()).delete();
                    }
                    if (request.getAudioPath() != null) {
                        new File(request.getAudioPath()).delete();
                    }
                    if (request.getOutputPath() != null) {
                        new File(request.getOutputPath()).delete();
                    }
                } catch (Exception e) {
                    logger.debug("Error cleaning up files for job: {}", requestId);
                }
            }
        }
        
        if (count > 0) {
            logger.info("Cleaned up {} old jobs (older than {} hours)", count, maxAgeHours);
        }
    }
    
    /**
     * Get default video width
     */
    public static int getDefaultVideoWidth() {
        return DEFAULT_VIDEO_WIDTH;
    }
    
    /**
     * Get default video height
     */
    public static int getDefaultVideoHeight() {
        return DEFAULT_VIDEO_HEIGHT;
    }
}