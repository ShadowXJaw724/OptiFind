package com.szukajmysie.sensor;

import android.content.Context;
import android.os.BatteryManager;

/**
 * Czujnik poziomu baterii urządzenia.
 * Korzysta z {@link BatteryManager}, odczytując aktualny poziom naładowania (0100%).
 */
public class BatterySource implements SensorSource {

    private final Context context;
    private int lastLevel = 0;

    public BatterySource(Context context) {
        this.context = context == null ? null : context.getApplicationContext();
    }

    @Override
    public String getName() { return "Bateria"; }

    @Override
    public boolean isAvailable() { return context != null; }

    @Override
    public void start() {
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