package com.szukajmysie.util;
import java.io.*;
import java.net.*;
public final class VoiceNoteUploader {
    private VoiceNoteUploader() {}
    public static String putFile(String targetUrl, File file) throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(targetUrl).openConnection();
        c.setRequestMethod("PUT");
        c.setDoOutput(true);
        c.setConnectTimeout(8000);
        c.setReadTimeout(15000);
        c.setRequestProperty("Content-Type", "audio/mp4");
        try (InputStream in = new FileInputStream(file); OutputStream out = c.getOutputStream()) {
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
        }
        int code = c.getResponseCode();
        c.disconnect();
        if (code < 200 || code >= 300) throw new IOException("HTTP " + code);
        return targetUrl;
    }
}