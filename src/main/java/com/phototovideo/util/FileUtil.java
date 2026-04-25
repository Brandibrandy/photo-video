package com.phototovideo.util;

import org.apache.commons.fileupload.FileItem;
import org.apache.commons.io.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * Utility class for file operations
 */
public class FileUtil {
    private static final Logger logger = LoggerFactory.getLogger(FileUtil.class);
    
    // Directory names
    private static final String UPLOAD_DIR = "uploads";
    private static final String OUTPUT_DIR = "outputs";
    private static final String TEMP_DIR = "temp";
    
    // Base path (can be configured via system property)
    private static final String BASE_PATH = System.getProperty("photo.video.base.path", 
            System.getProperty("java.io.tmpdir") + File.separator + "photo-to-video");
    
    /**
     * Initialize all required directories
     */
    public static void initializeDirectories() throws IOException {
        createDirectory(getUploadDir());
        createDirectory(getOutputDir());
        createDirectory(getTempDir());
        logger.info("Initialized directories at: {}", BASE_PATH);
    }
    
    /**
     * Create directory if it doesn't exist
     */
    private static void createDirectory(File dir) throws IOException {
        if (!dir.exists()) {
            Files.createDirectories(dir.toPath());
            logger.debug("Created directory: {}", dir.getAbsolutePath());
        }
    }
    
    /**
     * Get upload directory for a specific session
     */
    public static File getSessionUploadDir(String sessionId) throws IOException {
        File sessionDir = new File(getUploadDir(), sessionId);
        createDirectory(sessionDir);
        return sessionDir;
    }
    
    /**
     * Get output directory for a specific session
     */
    public static File getSessionOutputDir(String sessionId) throws IOException {
        File sessionDir = new File(getOutputDir(), sessionId);
        createDirectory(sessionDir);
        return sessionDir;
    }
    
    /**
     * Save uploaded file item to disk
     */
    public static File saveUploadedFile(FileItem fileItem, File targetDirectory, String originalFilename) 
            throws Exception {
        String safeFilename = sanitizeFilename(originalFilename);
        String uniqueFilename = generateUniqueFilename(safeFilename);
        File targetFile = new File(targetDirectory, uniqueFilename);
        
        fileItem.write(targetFile);
        logger.info("Saved file: {} ({} bytes)", targetFile.getAbsolutePath(), fileItem.getSize());
        
        return targetFile;
    }
    
    /**
     * Generate unique filename to prevent collisions
     */
    private static String generateUniqueFilename(String originalFilename) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String uuid = UUID.randomUUID().toString().substring(0, 8);
        String name = originalFilename.substring(0, originalFilename.lastIndexOf('.'));
        String extension = originalFilename.substring(originalFilename.lastIndexOf('.'));
        
        return String.format("%s_%s_%s%s", name, timestamp, uuid, extension);
    }
    
    /**
     * Sanitize filename to prevent path traversal attacks
     */
    private static String sanitizeFilename(String filename) {
        return filename.replaceAll("[^a-zA-Z0-9.-]", "_");
    }
    
    /**
     * Delete file or directory recursively
     */
    public static boolean deleteFileOrDirectory(File file) {
        if (file == null || !file.exists()) {
            return true;
        }
        
        try {
            if (file.isDirectory()) {
                FileUtils.deleteDirectory(file);
                logger.info("Deleted directory: {}", file.getAbsolutePath());
            } else {
                Files.delete(file.toPath());
                logger.info("Deleted file: {}", file.getAbsolutePath());
            }
            return true;
        } catch (IOException e) {
            logger.error("Failed to delete: {}", file.getAbsolutePath(), e);
            return false;
        }
    }
    
    /**
     * Clean up session files
     */
    public static void cleanupSession(String sessionId) {
        try {
            File uploadDir = new File(getUploadDir(), sessionId);
            File outputDir = new File(getOutputDir(), sessionId);
            
            deleteFileOrDirectory(uploadDir);
            deleteFileOrDirectory(outputDir);
            
            logger.info("Cleaned up session: {}", sessionId);
        } catch (Exception e) {
            logger.error("Failed to cleanup session: {}", sessionId, e);
        }
    }
    
    /**
     * Clean up old files (older than specified hours)
     */
    public static void cleanupOldFiles(int maxAgeHours) {
        try {
            long cutoffTime = System.currentTimeMillis() - (maxAgeHours * 3600 * 1000L);
            
            // Clean uploads directory
            cleanDirectoryByAge(getUploadDir(), cutoffTime);
            
            // Clean outputs directory
            cleanDirectoryByAge(getOutputDir(), cutoffTime);
            
            // Clean temp directory
            cleanDirectoryByAge(getTempDir(), cutoffTime);
            
            logger.info("Cleaned up files older than {} hours", maxAgeHours);
        } catch (IOException e) {
            logger.error("Failed to cleanup old files", e);
        }
    }
    
    /**
     * Delete files in directory older than cutoff time
     */
    private static void cleanDirectoryByAge(File directory, long cutoffTime) throws IOException {
        if (directory == null || !directory.exists()) {
            return;
        }
        
        Files.walkFileTree(directory.toPath(), new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                if (attrs.lastModifiedTime().toMillis() < cutoffTime) {
                    Files.delete(file);
                    logger.debug("Deleted old file: {}", file);
                }
                return FileVisitResult.CONTINUE;
            }
            
            @Override
            public FileVisitResult postVisitDirectory(Path dir, IOException exc) throws IOException {
                // Delete directory if empty
                try (DirectoryStream<Path> stream = Files.newDirectoryStream(dir)) {
                    if (!stream.iterator().hasNext()) {
                        Files.delete(dir);
                        logger.debug("Deleted empty directory: {}", dir);
                    }
                }
                return FileVisitResult.CONTINUE;
            }
        });
    }
    
    /**
     * Check if file exists and is readable
     */
    public static boolean isValidFile(File file) {
        return file != null && file.exists() && file.isFile() && file.canRead();
    }
    
    /**
     * Get file size in human readable format
     */
    public static String getHumanReadableSize(long size) {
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
     * Get upload directory
     */
    public static File getUploadDir() {
        return new File(BASE_PATH, UPLOAD_DIR);
    }
    
    /**
     * Get output directory
     */
    public static File getOutputDir() {
        return new File(BASE_PATH, OUTPUT_DIR);
    }
    
    /**
     * Get temp directory
     */
    public static File getTempDir() {
        return new File(BASE_PATH, TEMP_DIR);
    }
    
    /**
     * Get base path
     */
    public static String getBasePath() {
        return BASE_PATH;
    }
}