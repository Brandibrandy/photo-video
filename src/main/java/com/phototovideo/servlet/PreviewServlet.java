package com.phototovideo.servlet;

import com.phototovideo.model.MediaRequest;
import com.phototovideo.service.VideoCreationService;
import com.phototovideo.util.FileUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.io.RandomAccessFile;

@WebServlet("/api/preview")
public class PreviewServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(PreviewServlet.class);

    private VideoCreationService videoCreationService;

    @Override
    public void init() throws ServletException {
        super.init();
        videoCreationService = new VideoCreationService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String requestId = request.getParameter("requestId");
        if (requestId == null || requestId.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Request ID is required");
            return;
        }

        MediaRequest mediaRequest = videoCreationService.getJobStatus(requestId);
        if (mediaRequest == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Request not found");
            return;
        }
        if (!mediaRequest.isCompleted()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Video is not ready yet");
            return;
        }

        File videoFile = new File(mediaRequest.getOutputPath());
        if (!FileUtil.isValidFile(videoFile)) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Video file not found");
            return;
        }

        long fileLength = videoFile.length();
        long start = 0;
        long end = fileLength - 1;
        String rangeHeader = request.getHeader("Range");
        if (rangeHeader != null) {
            long[] range = parseRange(rangeHeader, fileLength);
            if (range == null) {
                response.setHeader("Content-Range", "bytes */" + fileLength);
                response.sendError(HttpServletResponse.SC_REQUESTED_RANGE_NOT_SATISFIABLE);
                return;
            }
            start = range[0];
            end = range[1];
            response.setStatus(HttpServletResponse.SC_PARTIAL_CONTENT);
            response.setHeader("Content-Range", "bytes " + start + "-" + end + "/" + fileLength);
        }

        long contentLength = end - start + 1;
        response.setContentType("video/mp4");
        response.setHeader("Content-Disposition",
                "inline; filename=\"" + mediaRequest.getOutputFilename() + "\"");
        response.setHeader("Accept-Ranges", "bytes");
        response.setHeader("Content-Length", Long.toString(contentLength));
        response.setHeader("Cache-Control", "private, no-cache");

        try (RandomAccessFile input = new RandomAccessFile(videoFile, "r");
             OutputStream output = response.getOutputStream()) {
            input.seek(start);
            byte[] buffer = new byte[64 * 1024];
            long remaining = contentLength;
            while (remaining > 0) {
                int bytesRead = input.read(buffer, 0, (int) Math.min(buffer.length, remaining));
                if (bytesRead < 0) {
                    throw new IOException("Video file ended before the requested range was read");
                }
                output.write(buffer, 0, bytesRead);
                remaining -= bytesRead;
            }
        } catch (IOException e) {
            logger.error("Error streaming video preview for request {}", requestId, e);
            if (!response.isCommitted()) {
                response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error loading video preview");
            }
        }
    }

    private long[] parseRange(String rangeHeader, long fileLength) {
        if (!rangeHeader.startsWith("bytes=") || rangeHeader.indexOf(',') >= 0) {
            return null;
        }

        String range = rangeHeader.substring("bytes=".length()).trim();
        int separator = range.indexOf('-');
        if (separator < 0) {
            return null;
        }

        try {
            String startText = range.substring(0, separator);
            String endText = range.substring(separator + 1);
            long start;
            long end;
            if (startText.isEmpty()) {
                long suffixLength = Long.parseLong(endText);
                if (suffixLength <= 0) {
                    return null;
                }
                start = Math.max(0, fileLength - suffixLength);
                end = fileLength - 1;
            } else {
                start = Long.parseLong(startText);
                end = endText.isEmpty() ? fileLength - 1 : Long.parseLong(endText);
            }

            if (start < 0 || start >= fileLength || end < start) {
                return null;
            }
            return new long[]{start, Math.min(end, fileLength - 1)};
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
