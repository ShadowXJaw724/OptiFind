package com.szukajmysie.sensor;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;

import java.util.concurrent.Executor;

/**
 * Czujnik biometryczny (odcisk palca).
 */
public class BiometricAuthSource implements SensorSource {

    private final AppCompatActivity activity;
    private final Executor executor;

    // Interfejs do przekazania wyniku do naszego okna
    public interface AuthCallback {
        void onSuccess();
        void onError(String error);
    }

    public BiometricAuthSource(AppCompatActivity activity) {
        this.activity = activity;
        this.executor = ContextCompat.getMainExecutor(activity);
    }

    @Override
    public String getName() { return "Odcisk palca"; }

    @Override
    public boolean isAvailable() { return true; }

    @Override
    public void start() { }

    @Override
    public void stop() { }

    @Override
    public SensorReading read() { return SensorReading.empty(); }

    /**
     * Wyświetla okienko z prośbą o odcisk palca.
     */
    public void authenticate(AuthCallback callback) {
        BiometricPrompt.PromptInfo promptInfo = new BiometricPrompt.PromptInfo.Builder()
                .setTitle("Weryfikacja Lidera")
                .setSubtitle("Przyłóż palec, aby potwierdzić tożsamość")
                .setNegativeButtonText("Anuluj")
                .build();

        BiometricPrompt biometricPrompt = new BiometricPrompt(activity, executor,
                new BiometricPrompt.AuthenticationCallback() {
                    @Override
                    public void onAuthenticationError(int errorCode, @NonNull CharSequence errString) {
                        super.onAuthenticationError(errorCode, errString);
                        callback.onError(errString.toString());
                    }

                    @Override
                    public void onAuthenticationSucceeded(@NonNull BiometricPrompt.AuthenticationResult result) {
                        super.onAuthenticationSucceeded(result);
                        callback.onSuccess();
                    }

                    @Override
                    public void onAuthenticationFailed() {
                        super.onAuthenticationFailed();
                        // Palec nie pasuje, można spróbować ponownie
                    }
                });

        biometricPrompt.authenticate(promptInfo);
    }
}