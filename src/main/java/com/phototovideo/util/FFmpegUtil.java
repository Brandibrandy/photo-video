package com.phototovideo.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Utility class for FFmpeg operations - OPTIMIZED for low-resource environments
 */
public class FFmpegUtil {
    private static final Logger logger = LoggerFactory.getLogger(FFmpegUtil.class);
    
    // FFmpeg command path
    private static String ffmpegPath = "ffmpeg";
    
    // Timeout for FFmpeg operations (seconds) - REDUCED for Render free tier
    private static final int TIMEOUT_SECONDS = 45;
    
    /**
     * Set custom FFmpeg path
     */
    public static void setFfmpegPath(String path) {
        ffmpegPath = path;
        logger.info("FFmpeg path set to: {}", path);
    }
    
    /**
     * Check if FFmpeg is available
     */
    public static boolean isFFmpegAvailable() {
        try {
            ProcessBuilder pb = new ProcessBuilder(ffmpegPath, "-version");
            Process process = pb.start();
            boolean completed = process.waitFor(5, TimeUnit.SECONDS);
            return completed && process.exitValue() == 0;
        } catch (Exception e) {
            logger.error("FFmpeg not available", e);
            return false;
        }
    }
    
    /**
     * Get audio duration in seconds
     */
    public static long getAudioDuration(File audioFile) throws IOException, InterruptedException {
        List<String> command = new ArrayList<>();
        command.add(ffmpegPath);
        command.add("-i");
        command.add(audioFile.getAbsolutePath());
        command.add("-f");
        command.add("null");
        command.add("-");
        
        ProcessBuilder pb = new ProcessBuilder(command);
        pb.redirectErrorStream(true);
        Process process = pb.start();
        
        StringBuilder output = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
            }
        }
        
        boolean completed = process.waitFor(15, TimeUnit.SECONDS);
        if (!completed) {
            process.destroyForcibly();
            return 30; // Default 30 seconds if can't detect
        }
        
        // Parse duration from output
        Pattern pattern = Pattern.compile("Duration: (\\d{2}):(\\d{2}):(\\d{2}\\.\\d{2})");
        Matcher matcher = pattern.matcher(output.toString());
        
        if (matcher.find()) {
            int hours = Integer.parseInt(matcher.group(1));
            int minutes = Integer.parseInt(matcher.group(2));
            double seconds = Double.parseDouble(matcher.group(3));
            long totalSeconds = (long) (hours * 3600 + minutes * 60 + seconds);
            
            // Limit to 60 seconds max for free tier
            if (totalSeconds > 60) {
                logger.warn("Audio duration {} seconds exceeds 60 second limit, truncating", totalSeconds);
                return 60;
            }
            return totalSeconds;
        }
        
        return 30; // Default fallback
    }
    
    /**
     * OPTIMIZED: Create video from photo and audio with FAST encoding
     * Designed for low-resource environments like Render free tier
     */
    public static boolean createVideoOptimized(File photoFile, File audioFile, File outputFile, 
                                              int width, int height, ProgressCallback callback) throws IOException, InterruptedException {
        
        List<String> command = new ArrayList<>();
        command.add(ffmpegPath);
        
        // Input photo (loop it to match audio duration)
        command.add("-loop");
        command.add("1");
        command.add("-i");
        command.add(photoFile.getAbsolutePath());
        
        // Input audio
        command.add("-i");
        command.add(audioFile.getAbsolutePath());
        
        // ULTRA FAST video codec settings for limited resources
        command.add("-c:v");
        command.add("libx264");
        command.add("-preset");
        command.add("ultrafast");     // Fastest encoding (was 'medium')
        command.add("-tune");
        command.add("stillimage");
        command.add("-crf");
        command.add("30");            // Lower quality = faster (was 23)
        
        // Scale video to desired dimensions (simpler scaling)
        command.add("-vf");
        command.add(String.format("scale=%d:%d:force_original_aspect_ratio=decrease,pad=%d:%d:(ow-iw)/2:(oh-ih)/2", 
                width, height, width, height));
        
        // Audio codec settings - LOWER BITRATE for speed
        command.add("-c:a");
        command.add("aac");
        command.add("-b:a");
        command.add("64k");           // Reduced from 128k
        
        // Shortest flag to make video duration match audio
        command.add("-shortest");
        
        // Output file (overwrite if exists)
        command.add("-y");
        command.add(outputFile.getAbsolutePath());
        
        // Add timeout to prevent hanging
        command.add("-timelimit");
        command.add("40");
        
        logger.info("Running OPTIMIZED FFmpeg command: {}", String.join(" ", command));
        
        ProcessBuilder pb = new ProcessBuilder(command);
        pb.redirectErrorStream(true);
        Process process = pb.start();
        
        // Read output for progress monitoring
        StringBuilder ffmpegOutput = new StringBuilder();
        Thread outputReader = new Thread(() -> {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                Pattern timePattern = Pattern.compile("time=(\\d{2}):(\\d{2}):(\\d{2}\\.\\d{2})");
                while ((line = reader.readLine()) != null) {
                    ffmpegOutput.append(line).append("\n");
                    logger.debug("FFmpeg: {}", line);
                    
                    // Parse progress if callback provided
                    if (callback != null) {
                        Matcher matcher = timePattern.matcher(line);
                        if (matcher.find()) {
                            int hours = Integer.parseInt(matcher.group(1));
                            int minutes = Integer.parseInt(matcher.group(2));
                            double seconds = Double.parseDouble(matcher.group(3));
                            double currentTime = hours * 3600 + minutes * 60 + seconds;
                            callback.onProgress(currentTime);
                        }
                    }
                }
            } catch (IOException e) {
                logger.debug("Error reading FFmpeg output", e);
            }
        });
        outputReader.start();
        
        // Wait for process with timeout (45 seconds max)
        boolean completed = process.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS);
        
        if (!completed) {
            process.destroyForcibly();
            logger.error("FFmpeg process timed out after {} seconds", TIMEOUT_SECONDS);
            logger.error("FFmpeg output: {}", ffmpegOutput.toString());
            return false;
        }
        
        int exitCode = process.exitValue();
        boolean success = exitCode == 0 && outputFile.exists() && outputFile.length() > 0;
        
        if (success) {
            logger.info("Video created successfully: {} ({} bytes)", 
                       outputFile.getAbsolutePath(), outputFile.length());
        } else {
            logger.error("FFmpeg failed with exit code: {}", exitCode);
            logger.error("FFmpeg output: {}", ffmpegOutput.toString());
        }
        
        return success;
    }
    
    /**
     * ULTRA FAST: Create video with minimal processing
     * Best for very short audio clips (< 30 seconds)
     */
    public static boolean createVideoUltraFast(File photoFile, File audioFile, File outputFile, 
                                               int width, int height) throws IOException, InterruptedException {
        
        List<String> command = new ArrayList<>();
        command.add(ffmpegPath);
        command.add("-loop");
        command.add("1");
        command.add("-i");
        command.add(photoFile.getAbsolutePath());
        command.add("-i");
        command.add(audioFile.getAbsolutePath());
        
        // Minimal settings for maximum speed
        command.add("-c:v");
        command.add("libx264");
        command.add("-preset");
        command.add("ultrafast");
        command.add("-crf");
        command.add("35");           // Very low quality but very fast
        command.add("-vf");
        command.add(String.format("scale=%d:%d", width, height));
        command.add("-c:a");
        command.add("copy");          // Copy audio without re-encoding (fastest)
        command.add("-shortest");
        command.add("-y");
        command.add(outputFile.getAbsolutePath());
        
        logger.info("Running ULTRA FAST FFmpeg command: {}", String.join(" ", command));
        
        ProcessBuilder pb = new ProcessBuilder(command);
        pb.redirectErrorStream(true);
        Process process = pb.start();
        
        // Shorter timeout for ultra fast
        boolean completed = process.waitFor(30, TimeUnit.SECONDS);
        
        if (!completed) {
            process.destroyForcibly();
            return false;
        }
        
        return process.exitValue() == 0 && outputFile.exists() && outputFile.length() > 0;
    }
    
    /**
     * Legacy method - kept for compatibility
     * Now redirects to optimized version
     */
    public static boolean createVideo(File photoFile, File audioFile, File outputFile, 
                                     int width, int height, ProgressCallback callback) throws IOException, InterruptedException {
        return createVideoOptimized(photoFile, audioFile, outputFile, width, height, callback);
    }
    
    /**
     * Get video information
     */
    public static VideoInfo getVideoInfo(File videoFile) throws IOException, InterruptedException {
        List<String> command = new ArrayList<>();
        command.add(ffmpegPath);
        command.add("-i");
        command.add(videoFile.getAbsolutePath());
        
        ProcessBuilder pb = new ProcessBuilder(command);
        pb.redirectErrorStream(true);
        Process process = pb.start();
        
        StringBuilder output = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
            }
        }
        
        process.waitFor(10, TimeUnit.SECONDS);
        
        VideoInfo info = new VideoInfo();
        
        // Parse duration
        Pattern durationPattern = Pattern.compile("Duration: (\\d{2}):(\\d{2}):(\\d{2}\\.\\d{2})");
        Matcher durationMatcher = durationPattern.matcher(output.toString());
        if (durationMatcher.find()) {
            int hours = Integer.parseInt(durationMatcher.group(1));
            int minutes = Integer.parseInt(durationMatcher.group(2));
            double seconds = Double.parseDouble(durationMatcher.group(3));
            info.durationSeconds = (long) (hours * 3600 + minutes * 60 + seconds);
        }
        
        // Parse resolution
        Pattern resolutionPattern = Pattern.compile("(\\d{3,4})x(\\d{3,4})");
        Matcher resolutionMatcher = resolutionPattern.matcher(output.toString());
        if (resolutionMatcher.find()) {
            info.width = Integer.parseInt(resolutionMatcher.group(1));
            info.height = Integer.parseInt(resolutionMatcher.group(2));
        }
        
        if (videoFile.exists()) {
            info.fileSizeBytes = videoFile.length();
        }
        
        return info;
    }
    
    /**
     * Progress callback interface
     */
    public interface ProgressCallback {
        void onProgress(double currentTimeSeconds);
    }
    
    /**
     * Video information container
     */
    public static class VideoInfo {
        public long durationSeconds;
        public int width;
        public int height;
        public long fileSizeBytes;
        
        @Override
        public String toString() {
            return String.format("VideoInfo{duration=%ds, resolution=%dx%d, size=%d bytes}", 
                                durationSeconds, width, height, fileSizeBytes);
        }
    }
}