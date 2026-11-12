package com.szukajmysie.sensor;

import java.util.ArrayList;
import java.util.List;

/**
 * Centralny rejestr czujników. Trzyma listę wszystkich
 * {@link SensorSource} i pozwala uruchamiać oraz zatrzymywać je zbiorczo.
 * <p>
 * Dodanie nowego czujnika to jedno wywołanie {@link #register(SensorSource)}.
 */
public class SensorRegistry {

    private final List<SensorSource> sensors = new ArrayList<>();

    /**
     * Rejestruje czujnik.
     *
     * @param source źródło danych do dodania
     */
    public void register(SensorSource source) {
        sensors.add(source);
    }

    /** @return wszystkie zarejestrowane czujniki */
    public List<SensorSource> getAll() {
        return sensors;
    }

    /**
     * Zwraca tylko czujniki faktycznie dostępne na urządzeniu
     * (z pominięciem zaslepek, których {@code isAvailable()} == false).
     *
     * @return lista aktywnych czujników
     */
    public List<SensorSource> getActive() {
        List<SensorSource> active = new ArrayList<>();
        for (SensorSource s : sensors) {
            if (s.isAvailable()) {
                active.add(s);
            }
        }
        return active;
    }

    /** Uruchamia wszystkie dostępne czujniki. */
    public void startAll() {
        for (SensorSource s : getActive()) {
            s.start();
        }
    }

    /** Zatrzymuje wszystkie zarejestrowane czujniki. */
    public void stopAll() {
        for (SensorSource s : sensors) {
            s.stop();
        }
    }
}
