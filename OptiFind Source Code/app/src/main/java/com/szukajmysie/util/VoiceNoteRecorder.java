package com.szukajmysie.util;
import android.content.Context;
import android.media.MediaRecorder;
import java.io.File;
public final class VoiceNoteRecorder {
    private MediaRecorder rec;
    private File file;
    private long startMs;
    public File start(Context c) throws Exception {
        stop();
        file = new File(c.getCacheDir(), "vn_" + System.currentTimeMillis() + ".m4a");
        rec = new MediaRecorder();
        rec.setAudioSource(MediaRecorder.AudioSource.MIC);
        rec.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
        rec.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
        rec.setAudioChannels(1);
        rec.setAudioEncodingBitRate(24000);
        rec.setAudioSamplingRate(16000);
        rec.setMaxDuration(20000);
        rec.setOutputFile(file.getAbsolutePath());
        rec.prepare(); rec.start();
        startMs = System.currentTimeMillis();
        return file;
    }
    public int stop() {
        if (rec == null) return 0;
        try { rec.stop(); } catch (Exception ignored) {}
        try { rec.release(); } catch (Exception ignored) {}
        rec = null;
        return (int) Math.max(0L, System.currentTimeMillis() - startMs);
    }
    public File getFile() { return file; }
}