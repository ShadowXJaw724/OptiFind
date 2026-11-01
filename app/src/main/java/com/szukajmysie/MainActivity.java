package com.szukajmysie;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.szukajmysie.sensor.BiometricAuthSource;

public class MainActivity extends AppCompatActivity {

    private TextView tvStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvStatus = findViewById(R.id.tvStatus);
        Button btnScan = findViewById(R.id.btnScan);

        // Tworzymy obiekt biometrii
        BiometricAuthSource biometric = new BiometricAuthSource(this);

        btnScan.setOnClickListener(v -> {
            biometric.authenticate(new BiometricAuthSource.AuthCallback() {
                @Override
                public void onSuccess() {
                    tvStatus.setText("Status: LIDER (Dowódca)");
                    Toast.makeText(MainActivity.this, "Uwierzytelniono pomyślnie!", Toast.LENGTH_SHORT).show();
                }

                @Override
                public void onError(String error) {
                    Toast.makeText(MainActivity.this, "Błąd: " + error, Toast.LENGTH_SHORT).show();
                }
            });
        });
    }
}