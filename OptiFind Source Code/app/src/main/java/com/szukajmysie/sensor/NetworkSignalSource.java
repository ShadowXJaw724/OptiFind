package com.szukajmysie.sensor;

/**
 * Czujnik siły sygnału sieci.
 */
public class NetworkSignalSource implements SensorSource {

    @Override
    public String getName() { return "Siła sygnału sieci"; }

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