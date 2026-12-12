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
 * FFmpeg operations for source-resolution, broadly compatible photo videos.
 */
public class FFmpegUtil {
    private static final Logger logger = LoggerFactory.getLogger(FFmpegUtil.class);
    
    private static String ffmpegPath = "ffmpeg";
    private static final int TIMEOUT_SECONDS = 600; // 10 minutes for long audio (increased for 1080p)
    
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
    
    public static double getAudioDuration(File audioFile) throws IOException, InterruptedException {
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
        
        boolean completed = process.waitFor(10, TimeUnit.SECONDS);
        if (!completed) {
            process.destroyForcibly();
            throw new IOException("Timed out while reading audio duration");
        }
        
        Pattern pattern = Pattern.compile("Duration: (\\d+):(\\d{2}):(\\d{2}\\.\\d+)");
        Matcher matcher = pattern.matcher(output.toString());
        
        if (matcher.find()) {
            int hours = Integer.parseInt(matcher.group(1));
            int minutes = Integer.parseInt(matcher.group(2));
            double seconds = Double.parseDouble(matcher.group(3));
            double totalSeconds = hours * 3600.0 + minutes * 60.0 + seconds;
            if (totalSeconds <= 0) {
                throw new IOException("Audio duration must be greater than zero");
            }
            logger.info("Detected audio duration: {} seconds ({} hours, {} minutes)", 
                       totalSeconds, hours, minutes);
            return totalSeconds;
        }
        
        throw new IOException("Could not determine audio duration");
    }
    
    /**
     * Encode the original image at its source dimensions using broadly supported H.264.
     */
    public static boolean createVideo(File photoFile, File audioFile, File outputFile,
                                      double audioDurationSeconds, ProgressCallback callback)
            throws IOException, InterruptedException {
        if (audioDurationSeconds <= 0) {
            throw new IOException("Audio duration must be greater than zero");
        }

        List<String> command = new ArrayList<>();
        command.add(ffmpegPath);
        command.add("-hide_banner");
        command.add("-loglevel");
        command.add("error");
        command.add("-loop");
        command.add("1");
        command.add("-framerate");
        command.add("1");
        command.add("-i");
        command.add(photoFile.getAbsolutePath());
        command.add("-i");
        command.add(audioFile.getAbsolutePath());
        command.add("-map");
        command.add("0:v:0");
        command.add("-map");
        command.add("1:a:0");
        command.add("-c:v");
        command.add("libx264");
        command.add("-preset");
        command.add("ultrafast");
        command.add("-crf");
        command.add("1");
        command.add("-profile:v");
        command.add("baseline");
        command.add("-pix_fmt");
        command.add("yuv420p");
        command.add("-color_range");
        command.add("tv");
        command.add("-colorspace");
        command.add("bt709");
        command.add("-color_primaries");
        command.add("bt709");
        command.add("-color_trc");
        command.add("bt709");
        command.add("-x264-params");
        command.add("colorprim=bt709:transfer=bt709:colormatrix=bt709:fullrange=off");
        command.add("-vf");
        command.add("pad=ceil(iw/2)*2:ceil(ih/2)*2");
        command.add("-c:a");
        command.add("aac");
        command.add("-b:a");
        command.add("192k");
        command.add("-t");
        command.add(Double.toString(audioDurationSeconds));
        command.add("-shortest");
        command.add("-movflags");
        command.add("+faststart");
        command.add("-progress");
        command.add("pipe:1");
        command.add("-nostats");
        command.add("-y");
        command.add(outputFile.getAbsolutePath());

        logger.info("Creating source-resolution H.264 video with live FFmpeg progress");
        logger.debug("Command: {}", String.join(" ", command));

        ProcessBuilder pb = new ProcessBuilder(command);
        pb.redirectErrorStream(true);
        Process process = pb.start();
        final long totalDurationMicros = Math.round(audioDurationSeconds * 1_000_000.0);
        Thread outputReader = new Thread(() -> {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (callback != null && line.startsWith("out_time_us=") && totalDurationMicros > 0) {
                        try {
                            long outputTimeMicros = Long.parseLong(line.substring("out_time_us=".length()));
                            double progress = outputTimeMicros * 100.0 / totalDurationMicros;
                            callback.onProgress(Math.min(99.0, Math.max(0.0, progress)));
                        } catch (NumberFormatException e) {
                            logger.debug("Ignoring invalid FFmpeg progress value: {}", line);
                        }
                    } else if (!line.contains("=")) {
                        logger.warn("FFmpeg: {}", line);
                    }
                }
            } catch (IOException e) {
                logger.warn("Could not read FFmpeg progress output", e);
            }
        }, "ffmpeg-progress-reader");
        outputReader.start();
        
        boolean completed = process.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS);
        
        if (!completed) {
            process.destroyForcibly();
            process.waitFor();
            outputReader.join();
            logger.error("FFmpeg timed out after {} seconds", TIMEOUT_SECONDS);
            return false;
        }
        
        outputReader.join();
        
        boolean success = process.exitValue() == 0 && outputFile.exists() && outputFile.length() > 0;
        
        if (success) {
            logger.info("Video created successfully: {} bytes", outputFile.length());
        } else {
            logger.error("FFmpeg failed to create the video, exit code: {}", process.exitValue());
        }
        
        return success;
    }
    
    /**
     * Simple fallback method - uses the main createVideo method
     */
    public static boolean createVideoSimple(File photoFile, File audioFile, File outputFile,
                                            double audioDurationSeconds)
            throws IOException, InterruptedException {
        return createVideo(photoFile, audioFile, outputFile, audioDurationSeconds, null);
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
        Pattern resolutionPattern = Pattern.compile("(\\d{1,5})x(\\d{1,5})");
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
        void onProgress(double progressPercent);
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