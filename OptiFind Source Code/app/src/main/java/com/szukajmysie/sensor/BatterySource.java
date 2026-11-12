package com.szukajmysie.sensor;

/**
 * Czujnik poziomu baterii urządzenia.
 */
public class BatterySource implements SensorSource {

    @Override
    public String getName() { return "Bateria"; }

    @Override
    public boolean isAvailable() { return true; }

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