package com.phototovideo.service;

import com.phototovideo.model.SupportedFormat;
import com.phototovideo.util.FileUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

/**
 * Service for processing and validating media files
 */
public class MediaProcessorService {
    private static final Logger logger = LoggerFactory.getLogger(MediaProcessorService.class);
    
    // Maximum file sizes (bytes)
    private static final long MAX_PHOTO_SIZE = 50 * 1024 * 1024;  // 50 MB
    private static final long MAX_AUDIO_SIZE = 100 * 1024 * 1024; // 100 MB
    private static final long MAX_DURATION_SECONDS = 3600;        // 1 hour
    
    /**
     * Validate photo file
     */
    public ValidationResult validatePhoto(File photoFile, String contentType) {
        ValidationResult result = new ValidationResult();
        
        // Check file exists
        if (photoFile == null || !photoFile.exists()) {
            result.setValid(false);
            result.setErrorMessage("Photo file does not exist");
            return result;
        }
        
        // Check file size
        if (photoFile.length() > MAX_PHOTO_SIZE) {
            result.setValid(false);
            result.setErrorMessage(String.format("Photo size exceeds maximum of %s", 
                                   getHumanReadableSize(MAX_PHOTO_SIZE)));
            return result;
        }
        
        if (photoFile.length() == 0) {
            result.setValid(false);
            result.setErrorMessage("Photo file is empty");
            return result;
        }
        
        // Check format
        SupportedFormat format = SupportedFormat.fromMimeType(contentType);
        if (format == null || format.getMediaType() != SupportedFormat.MediaType.IMAGE) {
            result.setValid(false);
            result.setErrorMessage("Unsupported photo format. Please use JPEG, PNG, GIF, or BMP");
            return result;
        }
        
        // Validate image can be read
        try {
            BufferedImage image = ImageIO.read(photoFile);
            if (image == null) {
                result.setValid(false);
                result.setErrorMessage("Cannot read image file - possibly corrupted");
                return result;
            }
            
            result.setWidth(image.getWidth());
            result.setHeight(image.getHeight());
            logger.info("Photo validated: {}x{}, {} bytes", image.getWidth(), image.getHeight(), photoFile.length());
        } catch (IOException e) {
            result.setValid(false);
            result.setErrorMessage("Error reading image: " + e.getMessage());
            return result;
        }
        
        result.setValid(true);
        return result;
    }
    
    /**
     * Validate audio file
     */
    public ValidationResult validateAudio(File audioFile, String contentType) {
        ValidationResult result = new ValidationResult();
        
        // Check file exists
        if (audioFile == null || !audioFile.exists()) {
            result.setValid(false);
            result.setErrorMessage("Audio file does not exist");
            return result;
        }
        
        // Check file size
        if (audioFile.length() > MAX_AUDIO_SIZE) {
            result.setValid(false);
            result.setErrorMessage(String.format("Audio size exceeds maximum of %s", 
                                   getHumanReadableSize(MAX_AUDIO_SIZE)));
            return result;
        }
        
        if (audioFile.length() == 0) {
            result.setValid(false);
            result.setErrorMessage("Audio file is empty");
            return result;
        }
        
        // Check format
        SupportedFormat format = SupportedFormat.fromMimeType(contentType);
        if (format == null || format.getMediaType() != SupportedFormat.MediaType.AUDIO) {
            result.setValid(false);
            result.setErrorMessage("Unsupported audio format. Please use MP3, WAV, M4A, or OGG");
            return result;
        }
        
        result.setValid(true);
        result.setDuration(30); // Default duration, will be updated by FFmpeg
        return result;
    }
    
    private String getHumanReadableSize(long size) {
        String[] units = {"B", "KB", "MB", "GB"};
        int unitIndex = 0;
        double displaySize = size;
        
        while (displaySize >= 1024 && unitIndex < units.length - 1) {
            displaySize /= 1024;
            unitIndex++;
        }
        
        return String.format("%.2f %s", displaySize, units[unitIndex]);
    }
    
    /**
     * Determine optimal video dimensions
     */
    public DimensionResult determineOptimalDimensions(int imageWidth, int imageHeight, 
                                                      int targetWidth, int targetHeight) {
        DimensionResult result = new DimensionResult();
        
        double imageAspect = (double) imageWidth / imageHeight;
        double targetAspect = (double) targetWidth / targetHeight;
        
        int finalWidth, finalHeight;
        
        if (imageAspect > targetAspect) {
            // Image is wider - fit to width
            finalWidth = targetWidth;
            finalHeight = (int) (targetWidth / imageAspect);
        } else {
            // Image is taller - fit to height
            finalHeight = targetHeight;
            finalWidth = (int) (targetHeight * imageAspect);
        }
        
        result.setWidth(finalWidth);
        result.setHeight(finalHeight);
        result.setSourceWidth(imageWidth);
        result.setSourceHeight(imageHeight);
        result.setTargetWidth(targetWidth);
        result.setTargetHeight(targetHeight);
        
        logger.debug("Optimal dimensions: {}x{} (from {}x{} to target {}x{})", 
                    finalWidth, finalHeight, imageWidth, imageHeight, targetWidth, targetHeight);
        
        return result;
    }
    
    /**
     * Validation result container
     */
    public static class ValidationResult {
        private boolean valid;
        private String errorMessage;
        private int width;
        private int height;
        private long duration;
        
        public boolean isValid() { return valid; }
        public void setValid(boolean valid) { this.valid = valid; }
        
        public String getErrorMessage() { return errorMessage; }
        public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
        
        public int getWidth() { return width; }
        public void setWidth(int width) { this.width = width; }
        
        public int getHeight() { return height; }
        public void setHeight(int height) { this.height = height; }
        
        public long getDuration() { return duration; }
        public void setDuration(long duration) { this.duration = duration; }
    }
    
    /**
     * Dimension result container
     */
    public static class DimensionResult {
        private int width;
        private int height;
        private int sourceWidth;
        private int sourceHeight;
        private int targetWidth;
        private int targetHeight;
        
        public int getWidth() { return width; }
        public void setWidth(int width) { this.width = width; }
        
        public int getHeight() { return height; }
        public void setHeight(int height) { this.height = height; }
        
        public int getSourceWidth() { return sourceWidth; }
        public void setSourceWidth(int sourceWidth) { this.sourceWidth = sourceWidth; }
        
        public int getSourceHeight() { return sourceHeight; }
        public void setSourceHeight(int sourceHeight) { this.sourceHeight = sourceHeight; }
        
        public int getTargetWidth() { return targetWidth; }
        public void setTargetWidth(int targetWidth) { this.targetWidth = targetWidth; }
        
        public int getTargetHeight() { return targetHeight; }
        public void setTargetHeight(int targetHeight) { this.targetHeight = targetHeight; }
    }
}