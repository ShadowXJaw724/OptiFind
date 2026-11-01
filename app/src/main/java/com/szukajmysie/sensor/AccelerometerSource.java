package com.szukajmysie.sensor;

/**
 * Czujnik nr 6 – akcelerometr.
 * Docelowo korzysta z {@code SensorManager} i typu
 * {@code Sensor.TYPE_ACCELEROMETER}; może służyć do wykrywania ruchu
 * lub upadku uczestnika (bezpieczeństwo w terenie).
 */
public class AccelerometerSource implements SensorSource {

    @Override
    public String getName() { return "Akcelerometr"; }

    @Override
    public boolean isAvailable() {
        // TODO: sprawdzić dostępność Sensor.TYPE_ACCELEROMETER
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
