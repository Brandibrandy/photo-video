package com.phototovideo.model;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Model class representing a media processing request
 */
public class MediaRequest {
    private String requestId;
    private String sessionId;
    private String photoPath;
    private String audioPath;
    private String outputPath;
    private String photoFilename;
    private String audioFilename;
    private String outputFilename;
    private RequestStatus status;
    private String errorMessage;
    private double progress;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private double audioDurationSeconds;
    private int videoWidth;
    private int videoHeight;
    
    public enum RequestStatus {
        PENDING("Pending"),
        UPLOADING("Uploading"),
        PROCESSING("Processing"),
        COMPLETED("Completed"),
        FAILED("Failed"),
        EXPIRED("Expired");
        
        private final String displayName;
        
        RequestStatus(String displayName) {
            this.displayName = displayName;
        }
        
        public String getDisplayName() {
            return displayName;
        }
    }
    
    public MediaRequest() {
        this.requestId = UUID.randomUUID().toString();
        this.status = RequestStatus.PENDING;
        this.progress = 0.0;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.videoWidth = 1280;  // Default HD width
        this.videoHeight = 720;   // Default HD height
    }
    
    // Getters and Setters
    public String getRequestId() {
        return requestId;
    }
    
    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }
    
    public String getSessionId() {
        return sessionId;
    }
    
    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }
    
    public String getPhotoPath() {
        return photoPath;
    }
    
    public void setPhotoPath(String photoPath) {
        this.photoPath = photoPath;
    }
    
    public String getAudioPath() {
        return audioPath;
    }
    
    public void setAudioPath(String audioPath) {
        this.audioPath = audioPath;
    }
    
    public String getOutputPath() {
        return outputPath;
    }
    
    public void setOutputPath(String outputPath) {
        this.outputPath = outputPath;
    }
    
    public String getPhotoFilename() {
        return photoFilename;
    }
    
    public void setPhotoFilename(String photoFilename) {
        this.photoFilename = photoFilename;
    }
    
    public String getAudioFilename() {
        return audioFilename;
    }
    
    public void setAudioFilename(String audioFilename) {
        this.audioFilename = audioFilename;
    }
    
    public String getOutputFilename() {
        return outputFilename;
    }
    
    public void setOutputFilename(String outputFilename) {
        this.outputFilename = outputFilename;
    }
    
    public RequestStatus getStatus() {
        return status;
    }
    
    public void setStatus(RequestStatus status) {
        this.status = status;
        this.updatedAt = LocalDateTime.now();
    }
    
    public String getErrorMessage() {
        return errorMessage;
    }
    
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
        this.status = RequestStatus.FAILED;
        this.updatedAt = LocalDateTime.now();
    }
    
    public double getProgress() {
        return progress;
    }
    
    public void setProgress(double progress) {
        this.progress = progress;
        this.updatedAt = LocalDateTime.now();
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    public double getAudioDurationSeconds() {
        return audioDurationSeconds;
    }
    
    public void setAudioDurationSeconds(double audioDurationSeconds) {
        this.audioDurationSeconds = audioDurationSeconds;
    }
    
    public int getVideoWidth() {
        return videoWidth;
    }
    
    public void setVideoWidth(int videoWidth) {
        this.videoWidth = videoWidth;
    }
    
    public int getVideoHeight() {
        return videoHeight;
    }
    
    public void setVideoHeight(int videoHeight) {
        this.videoHeight = videoHeight;
    }
    
    public boolean isCompleted() {
        return status == RequestStatus.COMPLETED;
    }
    
    public boolean isFailed() {
        return status == RequestStatus.FAILED;
    }
    
    public boolean isProcessing() {
        return status == RequestStatus.PROCESSING;
    }
    
    @Override
    public String toString() {
        return "MediaRequest{" +
                "requestId='" + requestId + '\'' +
                ", sessionId='" + sessionId + '\'' +
                ", status=" + status +
                ", progress=" + progress +
                ", createdAt=" + createdAt +
                '}';
    }
}