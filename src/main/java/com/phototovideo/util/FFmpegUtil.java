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
 * Utility class for FFmpeg operations
 */
public class FFmpegUtil {
    private static final Logger logger = LoggerFactory.getLogger(FFmpegUtil.class);
    
    // FFmpeg command path (can be overridden)
    private static String ffmpegPath = "ffmpeg";
    
    // Timeout for FFmpeg operations (seconds)
    private static final int TIMEOUT_SECONDS = 300;
    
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
        
        boolean completed = process.waitFor(30, TimeUnit.SECONDS);
        if (!completed) {
            process.destroyForcibly();
            throw new IOException("FFmpeg timeout while getting audio duration");
        }
        
        // Parse duration from output
        Pattern pattern = Pattern.compile("Duration: (\\d{2}):(\\d{2}):(\\d{2}\\.\\d{2})");
        Matcher matcher = pattern.matcher(output.toString());
        
        if (matcher.find()) {
            int hours = Integer.parseInt(matcher.group(1));
            int minutes = Integer.parseInt(matcher.group(2));
            double seconds = Double.parseDouble(matcher.group(3));
            return (long) (hours * 3600 + minutes * 60 + seconds);
        }
        
        throw new IOException("Could not parse audio duration");
    }
    
    /**
     * Create video from photo and audio
     */
    public static boolean createVideo(File photoFile, File audioFile, File outputFile, 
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
        
        // Video codec settings
        command.add("-c:v");
        command.add("libx264");
        command.add("-preset");
        command.add("medium");
        command.add("-tune");
        command.add("stillimage");
        command.add("-crf");
        command.add("23");
        
        // Scale video to desired dimensions
        command.add("-vf");
        command.add(String.format("scale=%d:%d:force_original_aspect_ratio=1,pad=%d:%d:(ow-iw)/2:(oh-ih)/2", 
                width, height, width, height));
        
        // Audio codec settings
        command.add("-c:a");
        command.add("aac");
        command.add("-b:a");
        command.add("128k");
        
        // Shortest flag to make video duration match audio
        command.add("-shortest");
        
        // Output file (overwrite if exists)
        command.add("-y");
        command.add(outputFile.getAbsolutePath());
        
        logger.info("Running FFmpeg command: {}", String.join(" ", command));
        
        ProcessBuilder pb = new ProcessBuilder(command);
        pb.redirectErrorStream(true);
        Process process = pb.start();
        
        // Monitor progress
        Thread monitorThread = null;
        if (callback != null) {
            monitorThread = monitorProgress(process, callback);
        }
        
        boolean completed = process.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS);
        
        if (monitorThread != null) {
            monitorThread.interrupt();
        }
        
        if (!completed) {
            process.destroyForcibly();
            logger.error("FFmpeg process timed out after {} seconds", TIMEOUT_SECONDS);
            return false;
        }
        
        int exitCode = process.exitValue();
        boolean success = exitCode == 0 && outputFile.exists() && outputFile.length() > 0;
        
        if (success) {
            logger.info("Video created successfully: {} ({} bytes)", 
                       outputFile.getAbsolutePath(), outputFile.length());
        } else {
            logger.error("FFmpeg failed with exit code: {}", exitCode);
        }
        
        return success;
    }
    
    /**
     * Monitor FFmpeg progress (parse encoding time)
     */
    private static Thread monitorProgress(Process process, ProgressCallback callback) {
        Thread thread = new Thread(() -> {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                Pattern timePattern = Pattern.compile("time=(\\d{2}):(\\d{2}):(\\d{2}\\.\\d{2})");
                
                while ((line = reader.readLine()) != null) {
                    Matcher matcher = timePattern.matcher(line);
                    if (matcher.find()) {
                        int hours = Integer.parseInt(matcher.group(1));
                        int minutes = Integer.parseInt(matcher.group(2));
                        double seconds = Double.parseDouble(matcher.group(3));
                        double currentTime = hours * 3600 + minutes * 60 + seconds;
                        callback.onProgress(currentTime);
                    }
                    logger.debug("FFmpeg: {}", line);
                }
            } catch (IOException e) {
                logger.debug("Error reading FFmpeg output", e);
            }
        });
        thread.start();
        return thread;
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
        
        // Parse file size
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