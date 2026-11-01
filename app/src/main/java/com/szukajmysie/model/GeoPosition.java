package com.szukajmysie.model;

/**
 * Pozycja geograficzna wraz ze znacznikiem czasu pomiaru.
 * Wartości pochodzą z modułu GPS urządzenia.
 */
public class GeoPosition {

    private double latitude;
    private double longitude;
    private long timestamp;

    /**
     * Tworzy pozycję geograficzną.
     *
     * @param latitude  szerokość geograficzna (stopnie)
     * @param longitude długość geograficzna (stopnie)
     * @param timestamp czas pomiaru (epoch millis)
     */
    public GeoPosition(double latitude, double longitude, long timestamp) {
        this.latitude = latitude;
        this.longitude = longitude;
        this.timestamp = timestamp;
    }

    /** @return szerokość geograficzna w stopniach */
    public double getLatitude() { return latitude; }

    /** @return długość geograficzna w stopniach */
    public double getLongitude() { return longitude; }

    /** @return czas pomiaru (epoch millis) */
    public long getTimestamp() { return timestamp; }

    /**
     * Oblicza odległość w metrach do innej pozycji (np. wzorem haversine).
     *
     * @param other druga pozycja
     * @return odległość w metrach
     */
    public double distanceTo(GeoPosition other) {
        // TODO: implementacja (haversine)
        return 0d;
    }
}
