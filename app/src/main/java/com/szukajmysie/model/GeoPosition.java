package com.szukajmysie.model;

/**
 * Pozycja geograficzna wraz ze znacznikiem czasu pomiaru.
 * Wartości pochodzą z modułu GPS urządzenia.
 */
public class GeoPosition {

    private static final double EARTH_RADIUS_M = 6371000.0;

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
     * Oblicza odległość w metrach do innej pozycji (wzór haversine).
     *
     * @param other druga pozycja
     * @return odległość w metrach (0, jeśli other == null)
     */
    public double distanceTo(GeoPosition other) {
        if (other == null) return 0d;
        double lat1 = Math.toRadians(this.latitude);
        double lat2 = Math.toRadians(other.latitude);
        double dLat = lat2 - lat1;
        double dLon = Math.toRadians(other.longitude - this.longitude);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                 + Math.cos(lat1) * Math.cos(lat2)
                 * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return EARTH_RADIUS_M * c;
    }
}