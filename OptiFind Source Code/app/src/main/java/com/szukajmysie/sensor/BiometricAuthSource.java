package com.szukajmysie.sensor;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;
import java.util.concurrent.Executor;

public class BiometricAuthSource implements SensorSource {

    private final AppCompatActivity activity;
    private final Executor executor;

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

    public void authenticate(AuthCallback callback) {
        BiometricPrompt.PromptInfo promptInfo = new BiometricPrompt.PromptInfo.Builder()
                .setTitle("Weryfikacja Lidera")
                .setSubtitle("Przylóz palec, aby potwierdzic tozsamosc")
                .setNegativeButtonText("Anuluj")
                .build();

        BiometricPrompt biometricPrompt = new BiometricPrompt(activity, executor,
                new BiometricPrompt.AuthenticationCallback() {
                    @Override
                    public void onAuthenticationError(int errorCode, @NonNull CharSequence errString) {
                        callback.onError(errString.toString());
                    }

                    @Override
                    public void onAuthenticationSucceeded(@NonNull BiometricPrompt.AuthenticationResult result) {
                        callback.onSuccess();
                    }

                    @Override
                    public void onAuthenticationFailed() {
                        // Celowo puste - niepowodzenie weryfikacji
                    }
                });

        biometricPrompt.authenticate(promptInfo);
    }
}