package com.szukajmysie.sensor;

/**
 * Czujnik nr 5 – uwierzytelnianie odciskiem palca (biometria).
 * Docelowo korzysta z {@code androidx.biometric.BiometricPrompt}
 * i służy do potwierdzenia tożsamości przy dołączaniu do zespołu.
 * <p>
 * W odróżnieniu od czujników ciągłych nie dostarcza strumienia odczytów,
 * lecz jednorazowy wynik uwierzytelnienia ({@link #authenticate()}).
 */
public class BiometricAuthSource implements SensorSource {

    @Override
    public String getName() { return "Odcisk palca (biometria)"; }

    @Override
    public boolean isAvailable() {
        // TODO: BiometricManager.canAuthenticate(...)
        return true;
    }

    @Override
    public void start() {
        // Brak nasłuchu ciągłego – uwierzytelnianie na żądanie.
    }

    @Override
    public void stop() {
        // Brak nasłuchu ciągłego.
    }

    @Override
    public SensorReading read() {
        return SensorReading.empty();
    }

    /**
     * Uruchamia proces uwierzytelnienia biometrycznego.
     *
     * @return {@code true}, jeśli użytkownik potwierdził tożsamość
     */
    public boolean authenticate() {
        // TODO: wyświetlić BiometricPrompt i zwrócić wynik
        return false;
    }
}
