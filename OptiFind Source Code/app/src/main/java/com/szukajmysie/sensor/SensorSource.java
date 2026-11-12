package com.szukajmysie.sensor;

/**
 * Wspólny kontrakt dla każdego źródła danych z czujnika lub podsystemu
 * urządzenia (GPS, żyroskop, bateria, sygnał sieci itd.).
 * <p>
 * Dzięki jednemu interfejsowi dodanie kolejnego czujnika sprowadza się
 * do napisania nowej klasy implementującej {@code SensorSource} i jej
 * zarejestrowania w {@link SensorRegistry} – bez zmian w pozostałej części
 * aplikacji. Czujniki jeszcze niezaimplementowane mogą istnieć jako
 * zaślepki ({@link #isAvailable()} zwraca {@code false}), co dokumentuje
 * zdolność systemu do ich obsługi.
 */
public interface SensorSource {

    /** @return czytelna nazwa czujnika (np. "GPS", "Żyroskop") */
    String getName();

    /** @return {@code true}, jeśli urządzenie udostępnia ten czujnik */
    boolean isAvailable();

    /** Rozpoczyna nasłuch/odczyt z czujnika. */
    void start();

    /** Zatrzymuje nasłuch/odczyt z czujnika. */
    void stop();

    /**
     * Zwraca ostatni dostępny odczyt.
     *
     * @return ostatni odczyt lub {@link SensorReading#empty()} gdy brak danych
     */
    SensorReading read();
}
