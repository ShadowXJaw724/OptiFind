package service;

import com.szukajmysie.model.ConnectionState;

/**
 * Dostarcza stan techniczny urządzenia: poziom baterii oraz stan łącza,
 * czytane z odpowiednich czujników (bateria, siła sygnału sieci).
 */
public class DeviceStateProvider {

    /**
     * Zwraca aktualny poziom baterii.
     *
     * @return poziom w procentach (0–100)
     */
    public int getBatteryLevel() {
        // TODO: odczyt z BatterySource
        return 0;
    }

    /**
     * Zwraca aktualny stan łącza wyznaczony na podstawie siły sygnału.
     *
     * @return stan łącza
     */
    public ConnectionState getConnectionState() {
        // TODO: odczyt z NetworkSignalSource i mapowanie na ConnectionState
        return ConnectionState.OFFLINE;
    }
}
