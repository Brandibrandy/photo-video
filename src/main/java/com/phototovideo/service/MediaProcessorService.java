package com.phototovideo.service;

import com.phototovideo.model.SupportedFormat;
import com.phototovideo.util.FFmpegUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.io.File;
import java.io.IOException;
import java.util.Iterator;

/**
 * Service for processing and validating media files - NO ARTIFICIAL LIMITS
 */
public class MediaProcessorService {
    private static final Logger logger = LoggerFactory.getLogger(MediaProcessorService.class);
    
    // Maximum file sizes (bytes) - increased to reasonable limits
    private static final long MAX_PHOTO_SIZE = 200 * 1024 * 1024;  // 200 MB (increased)
    private static final long MAX_AUDIO_SIZE = 500 * 1024 * 1024;  // 500 MB (increased)
    
    // NO duration limit - allow any length
    
    /**
     * Validate photo file - NO SIZE LIMIT
     */
    public ValidationResult validatePhoto(File photoFile, String contentType) {
        ValidationResult result = new ValidationResult();
        
        // Check file exists
        if (photoFile == null || !photoFile.exists()) {
            result.setValid(false);
            result.setErrorMessage("Photo file does not exist");
            return result;
        }
        
        // Check file size - warn but don't reject (unless extremely large)
        if (photoFile.length() > MAX_PHOTO_SIZE) {
            logger.warn("Photo size {} exceeds recommended maximum of {}", 
                       getHumanReadableSize(photoFile.length()), 
                       getHumanReadableSize(MAX_PHOTO_SIZE));
            // Still process but log warning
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
        
        // Read image dimensions without decoding the entire image into memory.
        try (ImageInputStream input = ImageIO.createImageInputStream(photoFile)) {
            if (input == null) {
                result.setValid(false);
                result.setErrorMessage("Cannot read image file - possibly corrupted");
                return result;
            }

            Iterator<ImageReader> readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) {
                result.setValid(false);
                result.setErrorMessage("Unsupported or corrupted image file");
                return result;
            }

            ImageReader reader = readers.next();
            try {
                reader.setInput(input, true, true);
                result.setWidth(reader.getWidth(0));
                result.setHeight(reader.getHeight(0));
            } finally {
                reader.dispose();
            }

            logger.info("Photo validated: {}x{}, {} bytes", 
                       result.getWidth(), result.getHeight(), photoFile.length());
        } catch (IOException e) {
            result.setValid(false);
            result.setErrorMessage("Error reading image: " + e.getMessage());
            return result;
        }
        
        result.setValid(true);
        return result;
    }
    
    /**
     * Validate audio file - NO DURATION LIMIT
     */
    public ValidationResult validateAudio(File audioFile, String contentType) {
        ValidationResult result = new ValidationResult();
        
        // Check file exists
        if (audioFile == null || !audioFile.exists()) {
            result.setValid(false);
            result.setErrorMessage("Audio file does not exist");
            return result;
        }
        
        // Check file size - warn but don't reject
        if (audioFile.length() > MAX_AUDIO_SIZE) {
            logger.warn("Audio size {} exceeds recommended maximum of {}", 
                       getHumanReadableSize(audioFile.length()), 
                       getHumanReadableSize(MAX_AUDIO_SIZE));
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
        
        // Get actual audio duration using FFmpeg
        try {
            double duration = FFmpegUtil.getAudioDuration(audioFile);
            result.setDuration(duration);
            logger.info("Audio validated: {} seconds ({} hours, {} minutes)", 
                       duration, duration / 3600, (duration % 3600) / 60);
        } catch (Exception e) {
            logger.warn("Could not detect audio duration", e);
            result.setValid(false);
            result.setErrorMessage("Could not determine audio duration: " + e.getMessage());
            return result;
        }
        
        result.setValid(true);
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
     * Validation result container
     */
    public static class ValidationResult {
        private boolean valid;
        private String errorMessage;
        private int width;
        private int height;
        private double duration;
        
        public boolean isValid() { return valid; }
        public void setValid(boolean valid) { this.valid = valid; }
        
        public String getErrorMessage() { return errorMessage; }
        public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
        
        public int getWidth() { return width; }
        public void setWidth(int width) { this.width = width; }
        
        public int getHeight() { return height; }
        public void setHeight(int height) { this.height = height; }
        
        public double getDuration() { return duration; }
        public void setDuration(double duration) { this.duration = duration; }
    }
    
}