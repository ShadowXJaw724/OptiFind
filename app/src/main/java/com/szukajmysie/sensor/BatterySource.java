package com.szukajmysie.sensor;

/**
 * Czujnik nr 3 – poziom baterii.
 * Docelowo korzysta z {@code BatteryManager} lub odbiornika
 * {@code ACTION_BATTERY_CHANGED}; wartość trafia do ikony uczestnika.
 */
public class BatterySource implements SensorSource {

    @Override
    public String getName() { return "Bateria"; }

    @Override
    public boolean isAvailable() { return true; }

    @Override
    public void start() {
        // TODO: rejestracja odbiornika stanu baterii
    }

    @Override
    public void stop() {
        // TODO: wyrejestrowanie odbiornika
    }

    @Override
    public SensorReading read() {
        // TODO: zwrócić poziom baterii (0–100) jako pojedynczą wartość
        return SensorReading.empty();
    }
}
