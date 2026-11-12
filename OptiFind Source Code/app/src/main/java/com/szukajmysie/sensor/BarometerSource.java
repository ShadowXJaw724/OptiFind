package com.szukajmysie.sensor;

/**
 * Czujnik barometryczny do szacowania wysokości w terenie górskim.
 */
public class BarometerSource implements SensorSource {

    @Override
    public String getName() { return "Barometr (wysokość)"; }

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