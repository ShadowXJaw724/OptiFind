package com.example.szukajmysie.data.model;

public class LocationState {
    private double latitude;
    private double longitude;
    private double altitude;
    private float speedKnots;
    private float bearingDegrees;
    private long lastUpdateTime;

    public LocationState(double latitude, double longitude, double altitude, float speedKnots, float bearingDegrees, long lastUpdateTime) {
        this.latitude = latitude;
        this.longitude = longitude;
        this.altitude = altitude;
        this.speedKnots = speedKnots;
        this.bearingDegrees = bearingDegrees;
        this.lastUpdateTime = lastUpdateTime;
    }

    // Gettery do pobierania danych
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public double getAltitude() { return altitude; }
    public float getSpeedKnots() { return speedKnots; }
    public float getBearingDegrees() { return bearingDegrees; }
    public long getLastUpdateTime() { return lastUpdateTime; }
}
