package com.szukajmysie.model;

/**
 * Pozycja geograficzna wraz ze znacznikiem czasu pomiaru.
 * Wartości pochodzą z modułu GPS urządzenia.
 */
public class GeoPosition {

    private final double latitude;
    private final double longitude;
    private final long timestamp;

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
     * Oblicza odległość w metrach do innej pozycji za pomocą wzoru Haversine.
     *
     * @param other druga pozycja
     * @return odległość w metrach
     */
    public double distanceTo(GeoPosition other) {
        if (other == null) return 0d;

        final int EARTH_RADIUS_METERS = 6371000;
        double lat1Rad = Math.toRadians(this.latitude);
        double lat2Rad = Math.toRadians(other.latitude);
        double deltaLatRad = Math.toRadians(other.latitude - this.latitude);
        double deltaLonRad = Math.toRadians(other.longitude - this.longitude);

        double a = Math.sin(deltaLatRad / 2) * Math.sin(deltaLatRad / 2)
                + Math.cos(lat1Rad) * Math.cos(lat2Rad)
                * Math.sin(deltaLonRad / 2) * Math.sin(deltaLonRad / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return EARTH_RADIUS_METERS * c;
    }
}