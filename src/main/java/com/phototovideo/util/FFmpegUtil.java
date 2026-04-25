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
 * Utility class for FFmpeg operations - ULTRA FAST using two-step process
 */
public class FFmpegUtil {
    private static final Logger logger = LoggerFactory.getLogger(FFmpegUtil.class);
    
    private static String ffmpegPath = "ffmpeg";
    private static final int TIMEOUT_SECONDS = 300; // 5 minutes for long audio
    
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
     * ULTRA FAST: Two-step process for video creation
     * Step 1: Create 1-second video from photo (single frame)
     * Step 2: Loop that video to match audio duration (stream copy - no re-encoding)
     */
    public static boolean createVideo(File photoFile, File audioFile, File outputFile, 
                                     int width, int height, ProgressCallback callback) throws IOException, InterruptedException {
        
        // Create temp file for the single-frame video
        File tempVideo = new File(outputFile.getParentFile(), "temp_" + System.currentTimeMillis() + ".mp4");
        
        try {
            // STEP 1: Create a 1-second video from the photo (single frame)
            logger.info("STEP 1: Creating single-frame video...");
            boolean step1Success = createSingleFrameVideo(photoFile, tempVideo, width, height);
            
            if (!step1Success) {
                logger.error("Failed to create single-frame video");
                return false;
            }
            
            // STEP 2: Loop the single-frame video to match audio duration
            logger.info("STEP 2: Looping video to match audio duration...");
            boolean step2Success = loopVideoToAudio(tempVideo, audioFile, outputFile, callback);
            
            if (!step2Success) {
                logger.error("Failed to loop video with audio");
                return false;
            }
            
            logger.info("✓ Video created successfully using two-step process");
            return true;
            
        } finally {
            // Clean up temp file
            if (tempVideo.exists()) {
                tempVideo.delete();
                logger.debug("Cleaned up temp file: {}", tempVideo.getName());
            }
        }
    }
    
    /**
     * Create a 1-second video from a photo (single frame)
     */
    private static boolean createSingleFrameVideo(File photoFile, File outputFile, 
                                                  int width, int height) throws IOException, InterruptedException {
        
        List<String> command = new ArrayList<>();
        command.add(ffmpegPath);
        command.add("-loop");
        command.add("1");
        command.add("-i");
        command.add(photoFile.getAbsolutePath());
        command.add("-c:v");
        command.add("libx264");
        command.add("-preset");
        command.add("ultrafast");
        command.add("-pix_fmt");
        command.add("yuv420p");
        command.add("-crf");
        command.add("23");
        command.add("-vf");
        command.add(String.format("scale=%d:%d:force_original_aspect_ratio=decrease,pad=%d:%d:(ow-iw)/2:(oh-ih)/2", 
                width, height, width, height));
        command.add("-t");
        command.add("1");  // 1 second duration
        command.add("-y");
        command.add(outputFile.getAbsolutePath());
        
        logger.debug("Creating single-frame video: {}", String.join(" ", command));
        
        ProcessBuilder pb = new ProcessBuilder(command);
        pb.redirectErrorStream(true);
        Process process = pb.start();
        
        // Read output
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                logger.debug("FFmpeg: {}", line);
            }
        }
        
        boolean completed = process.waitFor(30, TimeUnit.SECONDS);
        boolean success = completed && process.exitValue() == 0 && outputFile.exists() && outputFile.length() > 0;
        
        if (success) {
            logger.info("✓ Single-frame video created: {} bytes", outputFile.length());
        } else {
            logger.error("✗ Failed to create single-frame video");
        }
        
        return success;
    }
    
    /**
     * Loop the single-frame video to match audio duration using stream copy (FAST)
     */
    private static boolean loopVideoToAudio(File videoFile, File audioFile, File outputFile, 
                                           ProgressCallback callback) throws IOException, InterruptedException {
        
        // Get audio duration for progress tracking
        long audioDuration = getAudioDuration(audioFile);
        logger.info("Audio duration: {} seconds, will loop video to match", audioDuration);
        
        List<String> command = new ArrayList<>();
        command.add(ffmpegPath);
        command.add("-stream_loop");
        command.add("-1");  // Loop indefinitely
        command.add("-i");
        command.add(videoFile.getAbsolutePath());
        command.add("-i");
        command.add(audioFile.getAbsolutePath());
        command.add("-c:v");
        command.add("copy");  // CRITICAL: Copy video stream (no re-encoding!)
        command.add("-c:a");
        command.add("aac");
        command.add("-b:a");
        command.add("128k");
        command.add("-map");
        command.add("0:v:0");  // Take video from first input
        command.add("-map");
        command.add("1:a:0");  // Take audio from second input
        command.add("-shortest");  // Match audio duration
        command.add("-y");
        command.add(outputFile.getAbsolutePath());
        
        logger.info("Looping video with stream copy (ultra fast)");
        logger.debug("Command: {}", String.join(" ", command));
        
        ProcessBuilder pb = new ProcessBuilder(command);
        pb.redirectErrorStream(true);
        Process process = pb.start();
        
        // Read output and simulate progress
        Thread outputReader = new Thread(() -> {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                long startTime = System.currentTimeMillis();
                while ((line = reader.readLine()) != null) {
                    logger.debug("FFmpeg: {}", line);
                    
                    // Simulate progress based on time
                    if (callback != null && audioDuration > 0) {
                        long elapsed = (System.currentTimeMillis() - startTime) / 1000;
                        double progress = Math.min(95.0, (elapsed / (double) audioDuration) * 100.0);
                        callback.onProgress(progress);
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
            logger.info("✓ Video looped successfully: {} bytes", outputFile.length());
            
            // Final progress update
            if (callback != null) {
                callback.onProgress(100);
            }
        } else {
            logger.error("✗ Failed to loop video, exit code: {}", process.exitValue());
        }
        
        return success;
    }
    
    /**
     * Simple fallback method
     */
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
        void onProgress(double progressPercent);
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