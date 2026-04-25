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
 * Utility class for FFmpeg operations - PROPER VIDEO ENCODING
 * Creates playable videos with photo and audio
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
            
            logger.info("Detected audio duration: {} seconds ({} hours, {} minutes, {} seconds)", 
                       totalSeconds, hours, minutes, (long)seconds);
            
            return totalSeconds;
        }
        
        logger.warn("Could not parse audio duration, using default 30 seconds");
        return 30;
    }
    
    /**
     * MAIN METHOD: Create video from photo and audio - PROPER ENCODING FOR PLAYBACK
     * This creates a playable video with photo and audio
     */
    public static boolean createVideo(File photoFile, File audioFile, File outputFile, 
                                     int width, int height, ProgressCallback callback) throws IOException, InterruptedException {
        
        List<String> command = new ArrayList<>();
        command.add(ffmpegPath);
        
        // Input photo with proper framerate (CRITICAL for video)
        command.add("-loop");
        command.add("1");
        command.add("-framerate");
        command.add("30");           // 30 FPS - standard framerate
        command.add("-i");
        command.add(photoFile.getAbsolutePath());
        
        // Input audio
        command.add("-i");
        command.add(audioFile.getAbsolutePath());
        
        // Video codec settings - PROPER encoding for playback
        command.add("-c:v");
        command.add("libx264");
        command.add("-preset");
        command.add("medium");        // Good balance of speed and quality
        command.add("-pix_fmt");
        command.add("yuv420p");       // CRITICAL: Required for web playback
        command.add("-crf");
        command.add("23");            // Good quality
        command.add("-movflags");
        command.add("+faststart");    // CRITICAL: For web streaming
        
        // Video filter: scale, pad, and set framerate
        command.add("-vf");
        command.add(String.format("fps=30,scale=%d:%d:force_original_aspect_ratio=decrease,pad=%d:%d:(ow-iw)/2:(oh-ih)/2", 
                width, height, width, height));
        
        // Audio codec settings
        command.add("-c:a");
        command.add("aac");
        command.add("-b:a");
        command.add("128k");
        command.add("-ar");
        command.add("44100");         // Standard sample rate
        
        // Video duration matching (make video same length as audio)
        command.add("-shortest");
        
        // Output file (overwrite if exists)
        command.add("-y");
        command.add(outputFile.getAbsolutePath());
        
        logger.info("Creating video with proper encoding settings");
        logger.info("Input photo: {}", photoFile.getAbsolutePath());
        logger.info("Input audio: {}", audioFile.getAbsolutePath());
        logger.info("Output video: {}", outputFile.getAbsolutePath());
        logger.info("Video dimensions: {}x{}", width, height);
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
                    logger.info("FFmpeg: {}", line);
                    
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
        
        // Wait for process to complete
        boolean completed = process.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS);
        
        if (!completed) {
            process.destroyForcibly();
            logger.error("FFmpeg process timed out after {} seconds", TIMEOUT_SECONDS);
            logger.error("FFmpeg output: {}", ffmpegOutput.toString());
            return false;
        }
        
        outputReader.join();
        
        int exitCode = process.exitValue();
        
        // Verify the output file
        if (exitCode == 0 && outputFile.exists() && outputFile.length() > 0) {
            // Verify video can be read and is playable
            try {
                VideoInfo info = getVideoInfo(outputFile);
                if (info.durationSeconds > 0 && info.width > 0 && info.height > 0) {
                    logger.info("✓ VIDEO VERIFIED: duration={}s, resolution={}x{}, size={} bytes", 
                               info.durationSeconds, info.width, info.height, outputFile.length());
                    return true;
                } else {
                    logger.error("✗ Video verification failed - invalid duration or resolution");
                    return false;
                }
            } catch (Exception e) {
                logger.error("✗ Video verification error: {}", e.getMessage());
                return false;
            }
        } else {
            logger.error("✗ FFmpeg failed with exit code: {}", exitCode);
            logger.error("✗ FFmpeg output: {}", ffmpegOutput.toString());
            return false;
        }
    }
    
    /**
     * SIMPLE METHOD: Create video with minimal settings - Very reliable
     */
    public static boolean createVideoSimple(File photoFile, File audioFile, File outputFile, 
                                           int width, int height) throws IOException, InterruptedException {
        
        List<String> command = new ArrayList<>();
        command.add(ffmpegPath);
        command.add("-loop");
        command.add("1");
        command.add("-framerate");
        command.add("30");
        command.add("-i");
        command.add(photoFile.getAbsolutePath());
        command.add("-i");
        command.add(audioFile.getAbsolutePath());
        command.add("-c:v");
        command.add("libx264");
        command.add("-preset");
        command.add("fast");
        command.add("-pix_fmt");
        command.add("yuv420p");
        command.add("-crf");
        command.add("23");
        command.add("-vf");
        command.add(String.format("scale=%d:%d:force_original_aspect_ratio=decrease,pad=%d:%d:(ow-iw)/2:(oh-ih)/2", 
                width, height, width, height));
        command.add("-c:a");
        command.add("aac");
        command.add("-b:a");
        command.add("128k");
        command.add("-shortest");
        command.add("-y");
        command.add(outputFile.getAbsolutePath());
        
        logger.info("Running simple FFmpeg command");
        logger.info("Command: {}", String.join(" ", command));
        
        ProcessBuilder pb = new ProcessBuilder(command);
        pb.redirectErrorStream(true);
        Process process = pb.start();
        
        // Log output
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                logger.info("FFmpeg: {}", line);
            }
        }
        
        int exitCode = process.waitFor();
        
        if (exitCode == 0 && outputFile.exists() && outputFile.length() > 0) {
            logger.info("✓ Video created successfully: {} bytes", outputFile.length());
            return true;
        } else {
            logger.error("✗ FFmpeg failed with exit code: {}", exitCode);
            return false;
        }
    }
    
    /**
     * Get video information (duration, resolution, size)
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