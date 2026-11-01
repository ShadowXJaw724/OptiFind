package com.szukajmysie.sensor;

/**
 * Czujnik nr 2 – żyroskop.
 * Docelowo korzysta z {@code SensorManager} i typu
 * {@code Sensor.TYPE_GYROSCOPE}; dostarcza orientację/obrót urządzenia.
 */
public class GyroscopeSource implements SensorSource {

    @Override
    public String getName() { return "Żyroskop"; }

    @Override
    public boolean isAvailable() {
        // TODO: sprawdzić dostępność Sensor.TYPE_GYROSCOPE
        return true;
    }

    @Override
    public void start() {
        // TODO: registerListener na SensorManager
    }

    @Override
    public void stop() {
        // TODO: unregisterListener
    }

    @Override
    public SensorReading read() {
        // TODO: zwrócić ostatni odczyt [x, y, z]
        return SensorReading.empty();
    }
}
