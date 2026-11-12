package com.szukajmysie.service;

import com.szukajmysie.model.ConnectionState;

/**
 * Dostarcza stan techniczny urządzenia: poziom baterii oraz stan łącza.
 */
public class DeviceStateProvider {

    /**
     * Zwraca aktualny poziom baterii.
     *
     * @return poziom w procentach (0–100)
     */
    public int getBatteryLevel() {
        return 100;
    }

    /**
     * Zwraca aktualny stan łącza.
     *
     * @return stan łącza
     */
    public ConnectionState getConnectionState() {
        return ConnectionState.ONLINE;
    }
}