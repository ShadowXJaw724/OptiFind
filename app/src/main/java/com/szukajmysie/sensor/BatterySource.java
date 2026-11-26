package com.szukajmysie.sensor;

import android.content.Context;
import android.os.BatteryManager;

/**
 * Czujnik nr 3  poziom baterii.
 * Korzysta z {@link BatteryManager} odczytując aktualny poziom naładowania.
 * Wartość trafia do ikony uczestnika (0100%).
 */
public class BatterySource implements SensorSource {

    private final Context context;
    private int lastLevel = 0;

    public BatterySource(Context context) {
        this.context = context.getApplicationContext();
    }

    @Override
    public String getName() { return "Bateria"; }

    @Override
    public boolean isAvailable() { return context != null; }

    @Override
    public void start() {
        // Odczyt jednorazowy  BatteryManager nie wymaga rejestracji odbiornika
        read();
    }

    @Override
    public void stop() {
        // brak zasobów do zwolnienia
    }

    @Override
    public SensorReading read() {
        if (context == null) return SensorReading.empty();
        BatteryManager bm = (BatteryManager) context.getSystemService(Context.BATTERY_SERVICE);
        if (bm == null) return SensorReading.empty();
        int level = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
        if (level < 0) level = 0;
        if (level > 100) level = 100;
        lastLevel = level;
        return new SensorReading(new float[]{level}, System.currentTimeMillis());
    }

    /** @return ostatnio odczytany poziom baterii (0100) */
    public int getLastLevel() { return lastLevel; }
}