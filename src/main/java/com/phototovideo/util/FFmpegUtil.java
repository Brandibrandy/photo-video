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
 * Utility class for FFmpeg operations - FIXED VIDEO CREATION
 */
public class FFmpegUtil {
    private static final Logger logger = LoggerFactory.getLogger(FFmpegUtil.class);
    
    private static String ffmpegPath = "ffmpeg";
    private static final int TIMEOUT_SECONDS = 600;
    
    public static void setFfmpegPath(String path) {
        ffmpegPath = path;
        logger.info("FFmpeg path set to: {}", path);
    }
    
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
            return 30;
        }
        
        Pattern pattern = Pattern.compile("Duration: (\\d{2}):(\\d{2}):(\\d{2}\\.\\d{2})");
        Matcher matcher = pattern.matcher(output.toString());
        
        if (matcher.find()) {
            int hours = Integer.parseInt(matcher.group(1));
            int minutes = Integer.parseInt(matcher.group(2));
            double seconds = Double.parseDouble(matcher.group(3));
            long totalSeconds = (long) (hours * 3600 + minutes * 60 + seconds);
            logger.info("Detected audio duration: {} seconds", totalSeconds);
            return totalSeconds;
        }
        
        return 30;
    }
    
    /**
     * FIXED: Create video from photo and audio - WORKING VERSION
     */
    public static boolean createVideo(File photoFile, File audioFile, File outputFile, 
                                     int width, int height, ProgressCallback callback) throws IOException, InterruptedException {
        
        List<String> command = new ArrayList<>();
        command.add(ffmpegPath);
        
        // Use a different approach: create a video from image with duration
        command.add("-loop");
        command.add("1");
        command.add("-i");
        command.add(photoFile.getAbsolutePath());
        
        // Input audio
        command.add("-i");
        command.add(audioFile.getAbsolutePath());
        
        // Video encoding - SIMPLE and RELIABLE
        command.add("-c:v");
        command.add("libx264");
        command.add("-preset");
        command.add("fast");
        command.add("-pix_fmt");
        command.add("yuv420p");
        command.add("-crf");
        command.add("23");
        
        // Scale video
        command.add("-vf");
        command.add(String.format("scale=%d:%d:force_original_aspect_ratio=decrease,pad=%d:%d:(ow-iw)/2:(oh-ih)/2", 
                width, height, width, height));
        
        // Audio encoding
        command.add("-c:a");
        command.add("aac");
        command.add("-b:a");
        command.add("128k");
        command.add("-ar");
        command.add("44100");
        
        // Make video duration match audio
        command.add("-shortest");
        
        // Output
        command.add("-y");
        command.add(outputFile.getAbsolutePath());
        
        logger.info("Creating video with fixed FFmpeg command");
        logger.info("Command: {}", String.join(" ", command));
        
        ProcessBuilder pb = new ProcessBuilder(command);
        pb.redirectErrorStream(true);
        Process process = pb.start();
        
        // Read output and track progress
        Thread outputReader = new Thread(() -> {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                Pattern timePattern = Pattern.compile("time=(\\d{2}):(\\d{2}):(\\d{2}\\.\\d{2})");
                while ((line = reader.readLine()) != null) {
                    logger.info("FFmpeg: {}", line);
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
        
        boolean completed = process.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS);
        
        if (!completed) {
            process.destroyForcibly();
            logger.error("FFmpeg timed out");
            return false;
        }
        
        outputReader.join();
        
        boolean success = process.exitValue() == 0 && outputFile.exists() && outputFile.length() > 0;
        
        if (success) {
            logger.info("✓ Video created: {} bytes", outputFile.length());
        } else {
            logger.error("✗ FFmpeg failed with exit code: {}", process.exitValue());
        }
        
        return success;
    }
    
    public static boolean createVideoSimple(File photoFile, File audioFile, File outputFile, 
                                           int width, int height) throws IOException, InterruptedException {
        return createVideo(photoFile, audioFile, outputFile, width, height, null);
    }
    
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
        
        Pattern durationPattern = Pattern.compile("Duration: (\\d{2}):(\\d{2}):(\\d{2}\\.\\d{2})");
        Matcher durationMatcher = durationPattern.matcher(output.toString());
        if (durationMatcher.find()) {
            int hours = Integer.parseInt(durationMatcher.group(1));
            int minutes = Integer.parseInt(durationMatcher.group(2));
            double seconds = Double.parseDouble(durationMatcher.group(3));
            info.durationSeconds = (long) (hours * 3600 + minutes * 60 + seconds);
        }
        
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
    
    public interface ProgressCallback {
        void onProgress(double currentTimeSeconds);
    }
    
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