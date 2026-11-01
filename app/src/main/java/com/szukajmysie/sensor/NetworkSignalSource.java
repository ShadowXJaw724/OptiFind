package com.szukajmysie.sensor;

/**
 * Czujnik nr 4 – siła sygnału sieci.
 * Docelowo odczytuje siłę WiFi ({@code WifiManager.getRssi()}) lub
 * sygnał komórkowy ({@code SignalStrength}); wyznacza stan łącza uczestnika.
 */
public class NetworkSignalSource implements SensorSource {

    @Override
    public String getName() { return "Siła sygnału sieci"; }

    @Override
    public boolean isAvailable() { return true; }

    @Override
    public void start() {
        // TODO: nasłuch zmian siły sygnału
    }

    @Override
    public void stop() {
        // TODO: zatrzymanie nasłuchu
    }

    @Override
    public SensorReading read() {
        // TODO: zwrócić poziom sygnału (np. RSSI) jako wartość
        return SensorReading.empty();
    }
}
