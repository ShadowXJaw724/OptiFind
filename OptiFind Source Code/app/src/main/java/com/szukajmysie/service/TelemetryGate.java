package com.szukajmysie.service;
import com.szukajmysie.model.*;
public final class TelemetryGate {
    private long lastTs;
    private int lastBat = -1;
    private ConnectionState lastNet;
    private GeoPosition lastPos;
    private double overrideMeters;
    public void setOverrideMeters(double meters) { this.overrideMeters = Math.max(0.0, meters); }
    public boolean shouldSend(Participant p, long nowMs) {
        long minGap = p.getBatteryLevel() < 20 ? 600_000L : 180_000L;
        boolean batJump = lastBat < 0 || Math.abs(p.getBatteryLevel() - lastBat) >= 5;
        boolean netJump = p.getConnectionState() != lastNet;
        double minDist = overrideMeters > 0.0 ? overrideMeters : minMeters(p);
        boolean moved = p.getPosition() != null && (lastPos == null || p.getPosition().distanceTo(lastPos) >= minDist);
        if (!batJump && !netJump && !moved && nowMs - lastTs < minGap) return false;
        lastTs = nowMs; lastBat = p.getBatteryLevel(); lastNet = p.getConnectionState(); lastPos = p.getPosition();
        return true;
    }
    private double minMeters(Participant p) {
        for (String s : p.getSkills()) {
            if (s.equals("move:helikopter") || s.equals("move:samolot")) return 500.0;
            if (s.equals("move:auto") || s.equals("move:4x4") || s.equals("move:quad")) return 150.0;
            if (s.equals("move:rower") || s.equals("move:kon") || s.equals("move:narty") || s.equals("move:kajak") || s.equals("move:statek")) return 75.0;
        }
        return 35.0;
    }
}