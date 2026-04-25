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

/**
 * Service for video creation using FFmpeg
 */
public class VideoCreationService {
    private static final Logger logger = LoggerFactory.getLogger(VideoCreationService.class);
    
    // In-memory job storage (in production, use a database)
    private static final ConcurrentHashMap<String, MediaRequest> jobStore = new ConcurrentHashMap<>();
    
    // Thread pool for video processing
    private static final ExecutorService executorService = Executors.newFixedThreadPool(
        Runtime.getRuntime().availableProcessors()
    );
    
    // Default video dimensions
    private static final int DEFAULT_VIDEO_WIDTH = 1280;
    private static final int DEFAULT_VIDEO_HEIGHT = 720;
    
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
        request.setProgress(10.0);
        jobStore.put(request.getRequestId(), request);
        
        // Get files
        File photoFile = new File(request.getPhotoPath());
        File audioFile = new File(request.getAudioPath());
        
        // Validate files exist
        if (!photoFile.exists() || !audioFile.exists()) {
            throw new IOException("Input files not found");
        }
        
        request.setProgress(20.0);
        jobStore.put(request.getRequestId(), request);
        
        // Create output file
        File outputFile = new File(request.getOutputPath());
        File outputDir = outputFile.getParentFile();
        if (!outputDir.exists()) {
            outputDir.mkdirs();
        }
        
        request.setProgress(30.0);
        jobStore.put(request.getRequestId(), request);
        
        // Get audio duration for progress tracking
        long totalDuration = request.getAudioDurationSeconds();
        
        // Create progress callback
        FFmpegUtil.ProgressCallback callback = (currentTime) -> {
            if (totalDuration > 0) {
                double progress = 30.0 + (currentTime / totalDuration) * 60.0;
                request.setProgress(Math.min(progress, 95.0));
                jobStore.put(request.getRequestId(), request);
            }
        };
        
        request.setProgress(40.0);
        jobStore.put(request.getRequestId(), request);
        
        // Create video
        boolean success = FFmpegUtil.createVideo(
            photoFile,
            audioFile,
            outputFile,
            request.getVideoWidth(),
            request.getVideoHeight(),
            callback
        );
        
        if (!success) {
            throw new IOException("FFmpeg failed to create video");
        }
        
        request.setProgress(100.0);
        request.setStatus(MediaRequest.RequestStatus.COMPLETED);
        jobStore.put(request.getRequestId(), request);
        
        logger.info("Video created successfully: {}", request.getOutputPath());
        return request;
    }
    
    /**
     * Get job status
     */
    public MediaRequest getJobStatus(String requestId) {
        return jobStore.get(requestId);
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
            return true;
        }
        return false;
    }
    
    /**
     * Clean up old jobs
     */
    public void cleanupOldJobs(int maxAgeHours) {
        // Implementation would remove jobs older than maxAgeHours
        // For now, just log
        logger.info("Cleaning up jobs older than {} hours", maxAgeHours);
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