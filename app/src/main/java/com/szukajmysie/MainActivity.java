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
import androidx.preference.PreferenceManager;

import com.szukajmysie.data.InMemoryParticipantRepository;
import com.szukajmysie.data.ParticipantRepository;
import com.szukajmysie.model.Participant;
import com.szukajmysie.model.Role;
import com.szukajmysie.model.Team;
import com.szukajmysie.sensor.BiometricAuthSource;
import com.szukajmysie.service.TeamManager;

// === OSMDroid ===
import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;

public class MainActivity extends AppCompatActivity {

    private TextView tvStatus;
    private Button btnScan;
    private Button btnCreateTeam;
    private Button btnGetLocation;

    private MapView mapView; // <-- NOWE

    // Obiekty do zarządzania
    private Participant currentUser;
    private TeamManager teamManager;
    private Team currentTeam;
    private ParticipantRepository repository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // === NOWE: konfiguracja OSMDroid (musi być PRZED setContentView) ===
        Configuration.getInstance().load(
                getApplicationContext(),
                PreferenceManager.getDefaultSharedPreferences(getApplicationContext())
        );
        Configuration.getInstance().setUserAgentValue(getPackageName());

        setContentView(R.layout.activity_main);

        tvStatus = findViewById(R.id.tvStatus);
        btnScan = findViewById(R.id.btnScan);
        btnCreateTeam = findViewById(R.id.btnCreateTeam);
        btnGetLocation = findViewById(R.id.btnGetLocation);

        // === NOWE: inicjalizacja mapy ===
        mapView = findViewById(R.id.mapView);
        mapView.setTileSource(TileSourceFactory.MAPNIK);
        mapView.setMultiTouchControls(true);
        mapView.getController().setZoom(15.0);
        mapView.getController().setCenter(new GeoPoint(52.2297, 21.0122)); // start: Warszawa

        // Inicjalizacja managera i użytkownika
        repository = new InMemoryParticipantRepository();
        teamManager = new TeamManager(repository);
        currentUser = new Participant("user_1", "Jan Kowalski");

        btnCreateTeam.setEnabled(false);

        BiometricAuthSource biometric = new BiometricAuthSource(this);

        // LOGIKA BIOMETRII
        btnScan.setOnClickListener(v -> {
            biometric.authenticate(new BiometricAuthSource.AuthCallback() {
                @Override
                public void onSuccess() {
                    currentUser.setRole(Role.DOWODCA);
                    tvStatus.setText("Status: LIDER (Dowódca)");
                    btnCreateTeam.setEnabled(true);
                    Toast.makeText(MainActivity.this, "Uwierzytelniono pomyślnie!", Toast.LENGTH_SHORT).show();
                }

                @Override
                public void onError(String error) {
                    Toast.makeText(MainActivity.this, "Błąd: " + error, Toast.LENGTH_SHORT).show();
                }
            });
        });

        // --- LOGIKA GPS ---
        btnGetLocation.setOnClickListener(v -> {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 101);
                return;
            }

            LocationManager locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);
            Location location = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);

            if (location != null) {
                double lat = location.getLatitude();
                double lon = location.getLongitude();
                tvStatus.setText("Status: LIDER\nGPS: " + lat + ", " + lon);
                Toast.makeText(this, "Lokalizacja pobrana!", Toast.LENGTH_SHORT).show();

                // === NOWE: pokaż punkt na mapie ===
                showOnMap(lat, lon);
            } else {
                Toast.makeText(this, "Brak sygnału GPS. Poczekaj chwilę...", Toast.LENGTH_SHORT).show();
            }
        });

        // LOGIKA TWORZENIA ZESPOŁU
        btnCreateTeam.setOnClickListener(v -> {
            if (currentUser.getRole() == Role.DOWODCA) {
                currentTeam = teamManager.createTeam("Zespół Ratunkowy", currentUser);
                repository.save(currentUser);

                Toast.makeText(MainActivity.this, "Zespół utworzony!", Toast.LENGTH_LONG).show();
                tvStatus.setText("Status: LIDER ZESPOŁU\nNazwa: " + currentTeam.getName());
                btnCreateTeam.setEnabled(false);

                Intent intent = new Intent(MainActivity.this, TeamListActivity.class);
                intent.putExtra("team_name", currentTeam.getName());
                startActivity(intent);
            }
        });
    }

    // === NOWE: metoda pomocnicza do mapy ===
    private void showOnMap(double lat, double lon) {
        GeoPoint point = new GeoPoint(lat, lon);

        mapView.getController().setCenter(point);
        mapView.getController().animateTo(point);

        Marker marker = new Marker(mapView);
        marker.setPosition(point);
        marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        marker.setTitle("Twoja lokalizacja");

        mapView.getOverlays().clear();
        mapView.getOverlays().add(marker);
        mapView.invalidate();
    }

    // === NOWE: cykl życia mapy ===
    @Override
    protected void onResume() {
        super.onResume();
        if (mapView != null) mapView.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (mapView != null) mapView.onPause();
    }
}