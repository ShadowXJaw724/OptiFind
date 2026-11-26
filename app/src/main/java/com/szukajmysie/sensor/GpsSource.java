package com.szukajmysie.sensor;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;

import androidx.core.content.ContextCompat;

/**
 * Czujnik nr 1  lokalizacja GPS.
 * Wykorzystuje systemowy {@link LocationManager} (bez zależności Google Play Services).
 * Dostarcza bieżącą pozycję uczestnika jako [latitude, longitude, timestamp].
 */
public class GpsSource implements SensorSource {

    private final Context context;
    private LocationManager locationManager;
    private Location lastLocation;
    private LocationListener listener;

    public GpsSource(Context context) {
        this.context = context.getApplicationContext();
    }

    @Override
    public String getName() { return "GPS"; }

    @Override
    public boolean isAvailable() {
        if (context == null) return false;
        boolean hasPermission =
                ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
                        == PackageManager.PERMISSION_GRANTED
             || ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
                        == PackageManager.PERMISSION_GRANTED;
        if (!hasPermission) return false;
        LocationManager lm = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
        return lm != null && (lm.isProviderEnabled(LocationManager.GPS_PROVIDER)
                           || lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER));
    }

    @Override
    public void start() {
        if (!isAvailable()) return;
        locationManager = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
        if (locationManager == null) return;

        listener = new LocationListener() {
            @Override public void onLocationChanged(Location location) { lastLocation = location; }
            @Override public void onStatusChanged(String provider, int status, Bundle extras) {}
            @Override public void onProviderEnabled(String provider) {}
            @Override public void onProviderDisabled(String provider) {}
        };

        try {
            locationManager.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER, 2000L, 5f, listener);
            locationManager.requestLocationUpdates(
                    LocationManager.NETWORK_PROVIDER, 5000L, 10f, listener);
            Location last = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
            if (last != null) lastLocation = last;
        } catch (SecurityException ignored) {
            // brak uprawnień  isAvailable() powinno to wychwycić wcześniej
        }
    }

    @Override
    public void stop() {
        if (locationManager != null && listener != null) {
            try {
                locationManager.removeUpdates(listener);
            } catch (SecurityException ignored) {}
        }
        listener = null;
    }

    @Override
    public SensorReading read() {
        if (lastLocation == null) return SensorReading.empty();
        return new SensorReading(
                new float[]{
                        (float) lastLocation.getLatitude(),
                        (float) lastLocation.getLongitude(),
                        lastLocation.getTime()
                },
                lastLocation.getTime());
    }
}