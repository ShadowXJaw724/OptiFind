package com.szukajmysie.sensor;

/**
 * Czujnik dodatkowy (ZAŚLEPKA – asekuracja/rozszerzalność).
 * Pokazuje zdolność systemu do obsługi kompasu/magnetometru
 * ({@code Sensor.TYPE_MAGNETIC_FIELD}) do wyznaczania kierunku,
 * w którą patrzy uczestnik. Brak pełnej implementacji.
 */
public class CompassSource implements SensorSource {

    @Override
    public String getName() { return "Kompas (magnetometr)"; }

    @Override
    public boolean isAvailable() {
        return false; // placeholder – gotowe do rozbudowy
    }

    @Override
    public void start() {
        // TODO: podłączyć Sensor.TYPE_MAGNETIC_FIELD
    }

    @Override
    public void stop() {
        // TODO
    }

    @Override
    public SensorReading read() {
        return SensorReading.empty();
    }
}
