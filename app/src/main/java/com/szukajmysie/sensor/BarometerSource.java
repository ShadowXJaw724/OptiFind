package com.szukajmysie.sensor;

/**
 * Czujnik dodatkowy (ZAŚLEPKA – asekuracja/rozszerzalność).
 * Pokazuje, że system jest zdolny obsłużyć barometr
 * ({@code Sensor.TYPE_PRESSURE}) do szacowania wysokości w terenie górskim,
 * ale nie zawiera jeszcze pełnej implementacji.
 * <p>
 * {@link #isAvailable()} zwraca {@code false}, dlatego
 * {@link SensorRegistry#getActive()} pomija ten czujnik do czasu włączenia.
 */
public class BarometerSource implements SensorSource {

    @Override
    public String getName() { return "Barometr (wysokość)"; }

    @Override
    public boolean isAvailable() {
        return false; // placeholder – gotowe do rozbudowy
    }

    @Override
    public void start() {
        // TODO: podłączyć Sensor.TYPE_PRESSURE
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
