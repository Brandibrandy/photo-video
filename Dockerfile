# Multi-stage build for optimal image size
# Stage 1: Build the WAR file
FROM maven:3.9.5-eclipse-temurin-11 AS build

# Set working directory
WORKDIR /app

# Copy pom.xml first for dependency caching
COPY pom.xml .

# Download dependencies (cached unless pom.xml changes)
RUN mvn dependency:go-offline -B

# Copy source code
COPY src ./src

# Build the WAR file
RUN mvn clean package -DskipTests

# Stage 2: Runtime image
FROM tomcat:9.0.82-jdk11-openjdk-slim

# Install FFmpeg and required dependencies
RUN apt-get update && \
    apt-get install -y --no-install-recommends \
        ffmpeg \
        libx264-dev \
        libmp3lame-dev \
        libvorbis-dev \
        && \
    apt-get clean && \
    rm -rf /var/lib/apt/lists/*

# Verify FFmpeg installation
RUN ffmpeg -version

# Set environment variables
ENV CATALINA_OPTS="-Xms512m -Xmx1024m -Dfile.encoding=UTF-8"
ENV FFMPEG_PATH="/usr/bin/ffmpeg"
ENV PHOTO_VIDEO_BASE_PATH="/data/phototovideo"

# Create data directory for uploads and outputs
RUN mkdir -p /data/phototovideo/uploads && \
    mkdir -p /data/phototovideo/outputs && \
    mkdir -p /data/phototovideo/temp && \
    chmod -R 755 /data/phototovideo

# Remove default Tomcat apps for security
RUN rm -rf /usr/local/tomcat/webapps/*

# Copy WAR file from build stage
COPY --from=build /app/target/photo-to-video.war /usr/local/tomcat/webapps/ROOT.war

# Expose Tomcat port
EXPOSE 8080

# Health check
HEALTHCHECK --interval=30s --timeout=10s --start-period=40s --retries=3 \
    CMD curl -f http://localhost:8080/ || exit 1

# Start Tomcat
CMD ["catalina.sh", "run"]