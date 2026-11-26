package com.szukajmysie.service;

import android.content.Context;

import com.szukajmysie.model.ConnectionState;
import com.szukajmysie.sensor.BatterySource;
import com.szukajmysie.sensor.NetworkSignalSource;
import com.szukajmysie.sensor.SensorReading;

/**
 * Dostarcza stan techniczny urządzenia: poziom baterii oraz stan łącza,
 * czytane z odpowiednich czujników (bateria, siła sygnału sieci).
 */
public class DeviceStateProvider {

    private final BatterySource batterySource;
    private final NetworkSignalSource networkSource;

    public DeviceStateProvider(Context context) {
        this.batterySource = new BatterySource(context);
        this.networkSource = new NetworkSignalSource(context);
    }

    /** @return aktualny poziom baterii w procentach (0100) */
    public int getBatteryLevel() {
        SensorReading r = batterySource.read();
        float[] v = r.getValues();
        if (v.length == 0) return 0;
        return (int) v[0];
    }

    /**
     * Zwraca stan łącza wyznaczony na podstawie siły sygnału.
     * Poziom 0  OFFLINE, 12  SLABY_SYGNAL, 3+  ONLINE.
     *
     * @return stan łącza
     */
    public ConnectionState getConnectionState() {
        SensorReading r = networkSource.read();
        float[] v = r.getValues();
        if (v.length == 0) return ConnectionState.OFFLINE;
        float level = v[0]; // 0..4

        if (level >= 3) return ConnectionState.ONLINE;
        if (level >= 1) return ConnectionState.SLABY_SYGNAL;
        return ConnectionState.OFFLINE;
    }
}