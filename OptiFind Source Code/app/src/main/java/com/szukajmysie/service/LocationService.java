package com.szukajmysie.service;

import android.content.Context;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;

import androidx.annotation.NonNull;

import com.szukajmysie.model.GeoPosition;

/**
 * Usługa lokalizacji – łączy odczyt z modułu GPS z resztą aplikacji.
 */
public class LocationService {

    public interface PositionListener {
        void onPositionChanged(GeoPosition position);
    }

    private final Context context;
    private PositionListener positionListener;
    private GeoPosition currentPosition;
    private LocationManager locationManager;
    private LocationListener locationListenerImpl;

    public LocationService(Context context) {
        this.context = context;
        this.locationManager = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
    }

    public void startTracking() {
        if (locationManager == null) return;
        locationListenerImpl = new LocationListener() {
            @Override
            public void onLocationChanged(@NonNull Location location) {
                currentPosition = new GeoPosition(location.getLatitude(), location.getLongitude(), location.getTime());
                if (positionListener != null) {
                    positionListener.onPositionChanged(currentPosition);
                }
            }

            @Override
            public void onStatusChanged(String provider, int status, Bundle extras) {}

            @Override
            public void onProviderEnabled(@NonNull String provider) {}

            @Override
            public void onProviderDisabled(@NonNull String provider) {}
        };

        try {
            if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 30000L, minDistMeters(), locationListenerImpl);
            }
            if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                locationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 60000L, minDistMeters(), locationListenerImpl);
            }

            Location last = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
            if (last == null) {
                last = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
            }
            if (last != null) {
                currentPosition = new GeoPosition(last.getLatitude(), last.getLongitude(), last.getTime());
            }
        } catch (SecurityException e) {
            e.printStackTrace();
        }
    }

    public void stopTracking() {
        if (locationManager != null && locationListenerImpl != null) {
            try {
                locationManager.removeUpdates(locationListenerImpl);
            } catch (SecurityException e) {
                e.printStackTrace();
            }
        }
    }

    public GeoPosition getCurrentPosition() {
        return currentPosition;
    }

    public void setPositionListener(PositionListener listener) {
        this.positionListener = listener;
    }

    private float minDistMeters() {
        com.szukajmysie.data.LocalProfileStore ps = new com.szukajmysie.data.LocalProfileStore(context);
        double m = ps.getMinDistMeters();
        if (m > 0.0) return (float) m;
        String mv = ps.getCsv("move");
        if (mv.equals("helikopter") || mv.equals("samolot")) return 500.0f;
        if (mv.equals("auto") || mv.equals("4x4") || mv.equals("quad")) return 150.0f;
        if (mv.equals("rower") || mv.equals("kon") || mv.equals("narty") || mv.equals("kajak") || mv.equals("statek")) return 75.0f;
        return 35.0f;
    }
}