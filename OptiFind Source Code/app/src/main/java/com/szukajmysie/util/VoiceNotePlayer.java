package com.szukajmysie.util;
import android.media.*;
public final class VoiceNotePlayer {
    private MediaPlayer mp;
    public void play(String url) {
        stop();
        if (url == null || url.trim().isEmpty()) return;
        try {
            mp = new MediaPlayer();
            mp.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build());
            mp.setDataSource(url.trim());
            mp.setOnPreparedListener(MediaPlayer::start);
            mp.setOnCompletionListener(p -> stop());
            mp.setOnErrorListener((p, w, e) -> { stop(); return true; });
            mp.prepareAsync();
        } catch (Exception ex) { stop(); }
    }
    public void stop() {
        if (mp == null) return;
        try { mp.release(); } catch (Exception ignored) {}
        mp = null;
    }
}