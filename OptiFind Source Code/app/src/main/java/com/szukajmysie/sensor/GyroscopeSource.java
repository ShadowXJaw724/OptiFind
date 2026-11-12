package com.szukajmysie.sensor;

/**
 * Czujnik żyroskopu.
 */
public class GyroscopeSource implements SensorSource {

    @Override
    public String getName() { return "Żyroskop"; }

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