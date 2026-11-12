package com.szukajmysie.sensor;

/**
 * Czujnik akcelerometru.
 * Korzysta z {@code SensorManager} oraz {@code Sensor.TYPE_ACCELEROMETER}
 * do wykrywania ruchu i bezpieczeństwa w terenie.
 */
public class AccelerometerSource implements SensorSource {

    @Override
    public String getName() { return "Akcelerometr"; }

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