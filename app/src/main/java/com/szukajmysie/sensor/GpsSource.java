package com.szukajmysie.sensor;

/**
 * Czujnik nr 1 – lokalizacja GPS.
 * Docelowo opakowuje {@code FusedLocationProviderClient} i dostarcza
 * bieżącą pozycję uczestnika (rdzeń aplikacji „Szukajmy się”).
 */
public class GpsSource implements SensorSource {

    @Override
    public String getName() { return "GPS"; }

    @Override
    public boolean isAvailable() {
        // TODO: sprawdzić uprawnienia ACCESS_FINE_LOCATION i dostępność modułu
        return true;
    }

    @Override
    public void start() {
        // TODO: requestLocationUpdates przez FusedLocationProviderClient
    }

    @Override
    public void stop() {
        // TODO: removeLocationUpdates
    }

    @Override
    public SensorReading read() {
        // TODO: zwrócić ostatnią pozycję jako [latitude, longitude]
        return SensorReading.empty();
    }
}
