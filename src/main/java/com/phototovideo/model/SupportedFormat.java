package com.phototovideo.model;

import java.util.HashSet;
import java.util.Set;

/**
 * Enum representing supported file formats for photos and audio
 */
public enum SupportedFormat {
    // Photo formats
    JPEG("image/jpeg", "jpg", MediaType.IMAGE),
    PNG("image/png", "png", MediaType.IMAGE),
    GIF("image/gif", "gif", MediaType.IMAGE),
    BMP("image/bmp", "bmp", MediaType.IMAGE),
    
    // Audio formats
    MP3("audio/mpeg", "mp3", MediaType.AUDIO),
    WAV("audio/wav", "wav", MediaType.AUDIO),
    M4A("audio/mp4", "m4a", MediaType.AUDIO),
    OGG("audio/ogg", "ogg", MediaType.AUDIO);
    
    private final String mimeType;
    private final String extension;
    private final MediaType mediaType;
    
    SupportedFormat(String mimeType, String extension, MediaType mediaType) {
        this.mimeType = mimeType;
        this.extension = extension;
        this.mediaType = mediaType;
    }
    
    public enum MediaType {
        IMAGE, AUDIO
    }
    
    public String getMimeType() {
        return mimeType;
    }
    
    public String getExtension() {
        return extension;
    }
    
    public MediaType getMediaType() {
        return mediaType;
    }
    
    public static Set<SupportedFormat> getImageFormats() {
        Set<SupportedFormat> formats = new HashSet<>();
        for (SupportedFormat format : values()) {
            if (format.mediaType == MediaType.IMAGE) {
                formats.add(format);
            }
        }
        return formats;
    }
    
    public static Set<SupportedFormat> getAudioFormats() {
        Set<SupportedFormat> formats = new HashSet<>();
        for (SupportedFormat format : values()) {
            if (format.mediaType == MediaType.AUDIO) {
                formats.add(format);
            }
        }
        return formats;
    }
    
    public static SupportedFormat fromMimeType(String mimeType) {
        for (SupportedFormat format : values()) {
            if (format.mimeType.equalsIgnoreCase(mimeType)) {
                return format;
            }
        }
        return null;
    }
    
    public static SupportedFormat fromExtension(String extension) {
        for (SupportedFormat format : values()) {
            if (format.extension.equalsIgnoreCase(extension)) {
                return format;
            }
        }
        return null;
    }
}