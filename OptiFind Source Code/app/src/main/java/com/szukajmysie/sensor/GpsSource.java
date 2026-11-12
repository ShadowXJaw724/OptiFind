package com.szukajmysie.sensor;

/**
 * Czujnik lokalizacji GPS.
 */
public class GpsSource implements SensorSource {

    @Override
    public String getName() { return "GPS"; }

    @Override
    public boolean isAvailable() {
        return true;
    }

    @Override
    public void start() {
    }

    @Override
    public void stop() {
    }

    @Override
    public SensorReading read() {
        return SensorReading.empty();
    }
}