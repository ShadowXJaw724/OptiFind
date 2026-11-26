package com.szukajmysie.service;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.szukajmysie.model.GeoPosition;
import com.szukajmysie.sensor.GpsSource;
import com.szukajmysie.sensor.SensorReading;

/**
 * Usługa lokalizacji  łączy odczyt z modułu GPS z resztą aplikacji
 * i powiadamia o zmianach pozycji uczestnika.
 */
public class LocationService {

    private static final long POLL_INTERVAL_MS = 2000L;

    public interface PositionListener {
        void onPositionChanged(GeoPosition position);
    }

    private final GpsSource gpsSource;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private PositionListener listener;
    private GeoPosition lastPosition;
    private boolean tracking = false;

    private final Runnable pollRunnable = new Runnable() {
        @Override
        public void run() {
            if (!tracking) return;
            SensorReading r = gpsSource.read();
            float[] v = r.getValues();
            if (v.length >= 2) {
                GeoPosition pos = new GeoPosition(v[0], v[1], r.getTimestamp());
                lastPosition = pos;
                if (listener != null) listener.onPositionChanged(pos);
            }
            handler.postDelayed(this, POLL_INTERVAL_MS);
        }
    };

    public LocationService(Context context) {
        this.gpsSource = new GpsSource(context);
    }

    /** Rozpoczyna śledzenie pozycji (polling co 2 s). */
    public void startTracking() {
        if (tracking) return;
        if (!gpsSource.isAvailable()) return;
        tracking = true;
        gpsSource.start();
        handler.post(pollRunnable);
    }

    /** Zatrzymuje śledzenie pozycji. */
    public void stopTracking() {
        tracking = false;
        handler.removeCallbacks(pollRunnable);
        gpsSource.stop();
    }

    /** @return ostatnia znana pozycja lub null */
    public GeoPosition getCurrentPosition() {
        return lastPosition;
    }

    /** Ustawia obserwatora zmian pozycji. */
    public void setPositionListener(PositionListener listener) {
        this.listener = listener;
    }
}