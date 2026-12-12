# PhotoToVideo

PhotoToVideo is a web application for turning a single photo and an audio track into a downloadable MP4 video. Select or drag-and-drop your files in the browser, preview the image and audio, start the conversion, follow its progress, and download the finished video. The application uses Java Servlets and JSP for the web interface and FFmpeg for media processing.

## What the application does

- Accepts one photo in JPEG, PNG, GIF, or BMP format and one audio file in MP3, WAV, M4A, or OGG format.
- Shows a preview of the selected photo and an audio player so you can listen before converting.
- Validates the uploaded media and reports upload or conversion errors in the interface.
- Repeats the photo for the length of the audio track and encodes a high-quality, broadly compatible H.264 MP4 with BT.709 color metadata. The image is not resized; a one-pixel edge may be padded when needed for H.264 4:2:0 dimensions.
- Displays progress from FFmpeg's processed output timestamp, provides an inline video preview with seeking, and offers a download link when conversion is complete.
- Provides About, FAQ, Contact, Privacy, and Terms pages in addition to the converter.
- Offers a clear-session action to remove the current session's uploaded and generated files.

The converter accepts JPEG, PNG, GIF, and BMP photos (up to 50 MB in the browser) and MP3, WAV, M4A, and OGG audio (up to 100 MB in the browser). Conversion time depends on file size, audio length, and the computer running the application. The application processes one conversion at a time.

## Technology

- Java 11+
- Maven
- Java Servlets 4 / JSP, deployed on Apache Tomcat 9
- FFmpeg, available as `ffmpeg` on the server's `PATH`
- Docker Compose (optional)

## Run locally with Docker Compose

This is the quickest way to run the application. Install Docker Desktop and make sure its Docker engine is running.

Open **Command Prompt (CMD)** and run:

```cmd
cd /d C:\photo-to-video
docker compose up --build
```

The first build downloads the build and runtime images and may take a few minutes. When Tomcat has started, open [http://localhost:8080/](http://localhost:8080/) in your browser. Keep the command window open while using the app; press `Ctrl+C` to stop the running containers.

To start it in the background instead:

```cmd
docker compose up --build -d
docker compose logs -f phototovideo
```

Press `Ctrl+C` to stop viewing the logs. Stop the container with:

```cmd
docker compose down
```

Uploaded files and generated videos are kept in the Docker volume named `phototovideo-data`, including across container restarts. To remove the container and that stored data, run `docker compose down -v`.

## Run locally with Maven and Tomcat

Requires JDK 11+, Maven, Tomcat 9, and FFmpeg. Download Tomcat 9 from the [official page](https://tomcat.apache.org/download-90.cgi).

1. In one **Command Prompt** window, set Java and FFmpeg paths. These match the tested Windows setup; change them only if your installations are elsewhere.

   ```cmd
   set "JAVA_HOME=C:\Program Files\Java\jdk-25.0.2"
   set "PATH=%JAVA_HOME%\bin;C:\ffmpeg\bin;%PATH%"
   ```

2. Build the WAR:

   ```cmd
   cd /d C:\photo-to-video
   mvn clean package
   ```

3. Set Tomcat's path. This is the location installed for this setup:

   ```cmd
   set "CATALINA_HOME=%LOCALAPPDATA%\Programs\Apache\Tomcat\apache-tomcat-9.0.125"
   dir "%CATALINA_HOME%\bin\catalina.bat"
   ```

   ```cmd
   copy /Y target\photo-to-video.war "%CATALINA_HOME%\webapps\ROOT.war"
   ```

4. Start Tomcat:

   ```cmd
   call "%CATALINA_HOME%\bin\catalina.bat" run
   ```

5. Open [http://localhost:8080/](http://localhost:8080/). Check the response with `curl.exe -I http://localhost:8080/`. Press `Ctrl+C` in the Tomcat window to stop the server.

The application creates `uploads`, `outputs`, and `temp` directories under the configured location.

## Using the converter

1. Open the home page and select or drag in one supported photo and one supported audio file.
2. Check the photo and audio previews, then select **Create Video**.
3. Keep the page open while the upload and conversion progress is displayed.
4. When conversion completes, play or seek through the video preview, then select **Download Video** to save the MP4.
5. Use the clear-session action when you want to delete that browser session's uploaded and generated files.

## Project structure

```text
src/main/java/com/phototovideo/    Servlet, service, model, and media utility code
src/main/webapp/                   JSP pages and web application resources
src/main/webapp/WEB-INF/web.xml    Web application configuration
pom.xml                            Maven build and dependencies
Dockerfile                         Container image build
docker-compose.yml                 Local Docker Compose configuration
```
