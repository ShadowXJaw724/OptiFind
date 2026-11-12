package com.szukajmysie.sensor;

/**
 * Pojedynczy odczyt z czujnika. Przechowuje wartości liczbowe
 * (dokładne znaczenie zależy od konkretnego czujnika) oraz znacznik czasu.
 */
public class SensorReading {

    private final float[] values;
    private final long timestamp;

    /**
     * Tworzy odczyt.
     *
     * @param values    wartości odczytu (np. x, y, z dla żyroskopu)
     * @param timestamp czas odczytu (epoch millis)
     */
    public SensorReading(float[] values, long timestamp) {
        this.values = values;
        this.timestamp = timestamp;
    }

    /** @return wartości odczytu */
    public float[] getValues() { return values; }

    /** @return czas odczytu (epoch millis) */
    public long getTimestamp() { return timestamp; }

    /**
     * Zwraca pusty odczyt (używany przez czujniki-zaślepki, które
     * nie dostarczają jeszcze danych).
     *
     * @return pusty odczyt bez wartości
     */
    public static SensorReading empty() {
        return new SensorReading(new float[0], 0L);
    }
}
