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
 * Utility class for FFmpeg operations - OPTIMIZED for performance with NO artificial limits
 */
public class FFmpegUtil {
    private static final Logger logger = LoggerFactory.getLogger(FFmpegUtil.class);
    
    // FFmpeg command path
    private static String ffmpegPath = "ffmpeg";
    
    // Extended timeout for long audio files (10 minutes)
    private static final int TIMEOUT_SECONDS = 600;
    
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
     * Get audio duration in seconds - NO LIMITS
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
        
        boolean completed = process.waitFor(30, TimeUnit.SECONDS);
        if (!completed) {
            process.destroyForcibly();
            logger.warn("Could not detect audio duration, using default 30 seconds");
            return 30;
        }
        
        // Parse duration from output
        Pattern pattern = Pattern.compile("Duration: (\\d{2}):(\\d{2}):(\\d{2}\\.\\d{2})");
        Matcher matcher = pattern.matcher(output.toString());
        
        if (matcher.find()) {
            int hours = Integer.parseInt(matcher.group(1));
            int minutes = Integer.parseInt(matcher.group(2));
            double seconds = Double.parseDouble(matcher.group(3));
            long totalSeconds = (long) (hours * 3600 + minutes * 60 + seconds);
            
            // Log the duration but DO NOT cap it
            logger.info("Detected audio duration: {} seconds ({} hours, {} minutes, {} seconds)", 
                       totalSeconds, hours, minutes, (long)seconds);
            
            // NO LIMIT - return actual duration
            return totalSeconds;
        }
        
        logger.warn("Could not parse audio duration, using default 30 seconds");
        return 30;
    }
    
    /**
     * OPTIMIZED: Create video from photo and audio with FAST encoding
     * NO artificial limits - handles any duration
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
        
        // FAST video codec settings (optimized but no time limits)
        command.add("-c:v");
        command.add("libx264");
        command.add("-preset");
        command.add("ultrafast");     // Fastest encoding
        command.add("-tune");
        command.add("stillimage");
        command.add("-crf");
        command.add("28");            // Balance of quality/speed
        
        // Scale video to desired dimensions
        command.add("-vf");
        command.add(String.format("scale=%d:%d:force_original_aspect_ratio=decrease,pad=%d:%d:(ow-iw)/2:(oh-ih)/2", 
                width, height, width, height));
        
        // Audio codec settings - good quality
        command.add("-c:a");
        command.add("aac");
        command.add("-b:a");
        command.add("128k");          // Good quality audio
        
        // Shortest flag to make video duration match audio
        command.add("-shortest");
        
        // Output file (overwrite if exists)
        command.add("-y");
        command.add(outputFile.getAbsolutePath());
        
        // NO timelimit - allow any duration
        
        logger.info("Running OPTIMIZED FFmpeg command - processing audio of any duration");
        logger.debug("FFmpeg command: {}", String.join(" ", command));
        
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
        
        // Wait for process to complete (extended timeout for long audio)
        boolean completed = process.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS);
        
        if (!completed) {
            process.destroyForcibly();
            logger.error("FFmpeg process timed out after {} seconds", TIMEOUT_SECONDS);
            logger.error("FFmpeg output: {}", ffmpegOutput.toString());
            return false;
        }
        
        outputReader.join();
        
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
     * ULTRA FAST: Create video with minimal processing for very long files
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
        command.add("32");           // Lower quality but faster
        command.add("-vf");
        command.add(String.format("scale=%d:%d", width, height));
        command.add("-c:a");
        command.add("aac");
        command.add("-b:a");
        command.add("96k");
        command.add("-shortest");
        command.add("-y");
        command.add(outputFile.getAbsolutePath());
        
        logger.info("Running ULTRA FAST FFmpeg command for long audio");
        logger.debug("FFmpeg command: {}", String.join(" ", command));
        
        ProcessBuilder pb = new ProcessBuilder(command);
        pb.redirectErrorStream(true);
        Process process = pb.start();
        
        // Extended timeout for ultra fast mode
        boolean completed = process.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS);
        
        if (!completed) {
            process.destroyForcibly();
            logger.error("Ultra fast FFmpeg timed out");
            return false;
        }
        
        return process.exitValue() == 0 && outputFile.exists() && outputFile.length() > 0;
    }
    
    /**
     * Legacy method - kept for compatibility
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