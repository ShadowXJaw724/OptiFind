package com.szukajmysie.service;

import com.szukajmysie.model.GeoPosition;

/**
 * Usługa lokalizacji – łączy odczyt z modułu GPS z resztą aplikacji.
 */
public class LocationService {

    public interface PositionListener {
        void onPositionChanged(GeoPosition position);
    }

    private PositionListener positionListener;
    private GeoPosition currentPosition;

    public void startTracking() {
    }

    public void stopTracking() {
    }

    public GeoPosition getCurrentPosition() {
        return currentPosition;
    }

    public void setPositionListener(PositionListener listener) {
        this.positionListener = listener;
    }
}