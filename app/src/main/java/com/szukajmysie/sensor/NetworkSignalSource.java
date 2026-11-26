package com.szukajmysie.sensor;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.net.wifi.WifiManager;
import android.os.Build;

/**
 * Czujnik nr 4  siła sygnału sieci.
 * Odczytuje siłę WiFi (RSSI) lub  gdy WiFi niedostępne  sprawdza
 * ogólny stan połączenia (komórkowe/ethernet). Zwraca poziom 04
 * (jak kreski" w telefonie) oraz wartość RSSI w drugiej komórce.
 */
public class NetworkSignalSource implements SensorSource {

    private final Context context;
    private float lastLevel = 0f;

    public NetworkSignalSource(Context context) {
        this.context = context.getApplicationContext();
    }

    @Override
    public String getName() { return "Siła sygnału sieci"; }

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

        int level = 0;
        int rssi = -127;

        // 1. Spróbuj WiFi
        WifiManager wifi = (WifiManager) context.getApplicationContext()
                .getSystemService(Context.WIFI_SERVICE);
        if (wifi != null && wifi.isWifiEnabled()) {
            rssi = wifi.getConnectionInfo().getRssi();
            if (rssi != -127 && rssi != 0) {
                // calculateSignalLevel zwraca 0..4
                level = WifiManager.calculateSignalLevel(rssi, 5);
            }
        }

        // 2. Fallback: sprawdź czy jest jakiekolwiek połączenie
        if (level == 0) {
            ConnectivityManager cm = (ConnectivityManager)
                    context.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm != null) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    NetworkCapabilities caps = cm.getNetworkCapabilities(cm.getActiveNetwork());
                    if (caps != null && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) {
                        level = 3; // jest internet, ale nie znamy siły  przyjmijmy dobre"
                    }
                } else {
                    // starsze API  wystarczy że activeNetwork != null
                    if (cm.getActiveNetworkInfo() != null && cm.getActiveNetworkInfo().isConnected()) {
                        level = 3;
                    }
                }
            }
        }

        lastLevel = level;
        return new SensorReading(new float[]{level, rssi}, System.currentTimeMillis());
    }

    /** @return ostatnio odczytany poziom sygnału (04) */
    public float getLastLevel() { return lastLevel; }
}