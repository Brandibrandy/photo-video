# Multi-stage Dockerfile for Photo to Video Converter
# Stage 1: Build the WAR file
FROM maven:3.9-eclipse-temurin-11 AS builder

WORKDIR /app

# Copy Maven project files
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy source code
COPY src ./src

# Build the WAR file
RUN mvn clean package -DskipTests

# Stage 2: Run the application
FROM tomcat:9.0-jdk11-openjdk-slim

# Install FFmpeg and dependencies
RUN apt-get update && \
    apt-get install -y \
        ffmpeg \
        curl \
        wget \
        && \
    apt-get clean && \
    rm -rf /var/lib/apt/lists/* && \
    ffmpeg -version

# Set environment variables
ENV CATALINA_HOME=/usr/local/tomcat
ENV JAVA_OPTS="-Xms512m -Xmx1024m -Dfile.encoding=UTF-8"
ENV FFMPEG_PATH=/usr/bin/ffmpeg
ENV PHOTO_VIDEO_BASE_PATH=/data/phototovideo

# Disable the shutdown port for security
RUN sed -i 's/port="8005"/port="-1"/' ${CATALINA_HOME}/conf/server.xml

# Remove default ROOT app
RUN rm -rf ${CATALINA_HOME}/webapps/*

# Create temporary directories for photo and video processing
RUN mkdir -p /tmp/photo-to-video && \
    chmod 777 /tmp/photo-to-video && \
    mkdir -p ${CATALINA_HOME}/temp/photo-to-video && \
    chmod 777 ${CATALINA_HOME}/temp/photo-to-video && \
    mkdir -p /data/phototovideo/uploads && \
    mkdir -p /data/phototovideo/outputs && \
    mkdir -p /data/phototovideo/temp && \
    chmod -R 777 /data/phototovideo

# Copy WAR from builder stage and rename to ROOT.war
COPY --from=builder /app/target/photo-to-video.war ${CATALINA_HOME}/webapps/ROOT.war

# Expose port
EXPOSE 8080

# Health check
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
    CMD curl -f http://localhost:8080/ || exit 1

# Start Tomcat
CMD ["catalina.sh", "run"]