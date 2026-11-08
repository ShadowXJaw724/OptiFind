package com.szukajmysie;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.szukajmysie.data.InMemoryParticipantRepository;
import com.szukajmysie.data.ParticipantRepository;
import com.szukajmysie.model.Participant;
import com.szukajmysie.model.Role;
import com.szukajmysie.model.Team;
import com.szukajmysie.sensor.BiometricAuthSource;
import com.szukajmysie.service.TeamManager;

public class MainActivity extends AppCompatActivity {

    private TextView tvStatus;
    private Button btnScan;
    private Button btnCreateTeam;
    private Button btnGetLocation;

    // Obiekty do zarządzania
    private Participant currentUser;
    private TeamManager teamManager;
    private Team currentTeam;
    private ParticipantRepository repository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvStatus = findViewById(R.id.tvStatus);
        btnScan = findViewById(R.id.btnScan);
        btnCreateTeam = findViewById(R.id.btnCreateTeam);
        btnGetLocation = findViewById(R.id.btnGetLocation);

        // Inicjalizacja managera i użytkownika
        teamManager = new TeamManager();
        repository = new InMemoryParticipantRepository();
        currentUser = new Participant("user_1", "Jan Kowalski");

        // UKRYWAMY przycisk tworzenia zespołu na start
        btnCreateTeam.setEnabled(false);

        BiometricAuthSource biometric = new BiometricAuthSource(this);

        // LOGIKA BIOMETRII
        btnScan.setOnClickListener(v -> {
            biometric.authenticate(new BiometricAuthSource.AuthCallback() {
                @Override
                public void onSuccess() {
                    currentUser.setRole(Role.DOWODCA);
                    tvStatus.setText("Status: LIDER (Dowódca)");
                    btnCreateTeam.setEnabled(true); // Odblokowujemy
                    Toast.makeText(MainActivity.this, "Uwierzytelniono pomyślnie!", Toast.LENGTH_SHORT).show();
                }

                @Override
                public void onError(String error) {
                    Toast.makeText(MainActivity.this, "Błąd: " + error, Toast.LENGTH_SHORT).show();
                }
            }); // Tutaj zamykamy biometrię
        });

        // --- LOGIKA GPS ---
        btnGetLocation.setOnClickListener(v -> {
            // Sprawdzamy uprawnienia
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 101);
                return;
            }

            // Pobieramy lokalizację
            LocationManager locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);
            Location location = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);

            if (location != null) {
                double lat = location.getLatitude();
                double lon = location.getLongitude();
                tvStatus.setText("Status: LIDER\nGPS: " + lat + ", " + lon);
                Toast.makeText(this, "Lokalizacja pobrana!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Brak sygnału GPS. Poczekaj chwilę...", Toast.LENGTH_SHORT).show();
            }
        }); // Tutaj zamykamy GPS

        // LOGIKA TWORZENIA ZESPOŁU
        btnCreateTeam.setOnClickListener(v -> {
            if (currentUser.getRole() == Role.DOWODCA) {
                currentTeam = teamManager.createTeam("Zespół Ratunkowy", currentUser);
                repository.save(currentUser);

                Toast.makeText(MainActivity.this, "Zespół utworzony!", Toast.LENGTH_LONG).show();
                tvStatus.setText("Status: LIDER ZESPOŁU\nNazwa: " + currentTeam.getName());
                btnCreateTeam.setEnabled(false);

                // Przejście do listy uczestników
                Intent intent = new Intent(MainActivity.this, TeamListActivity.class);
                startActivity(intent);
            }
        });
    }
}