package com.szukajmysie.sensor;

/**
 * Czujnik kompasu / magnetometru.
 */
public class CompassSource implements SensorSource {

    @Override
    public String getName() { return "Kompas (magnetometr)"; }

    @Override
    public boolean isAvailable() {
        return false;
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