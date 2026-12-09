package com.szukajmysie;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.szukajmysie.data.InMemoryParticipantRepository;
import com.szukajmysie.data.LocalProfileStore;
import com.szukajmysie.data.LocalProfileStore;
import com.szukajmysie.data.ParticipantRepository;
import com.szukajmysie.model.Participant;
import com.szukajmysie.model.Role;
import com.szukajmysie.data.TeamSession;
import com.szukajmysie.model.Team;
import com.szukajmysie.model.TeamGovernance;
import com.szukajmysie.sensor.BiometricAuthSource;
import com.szukajmysie.service.TeamManager;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Main screen: business logic stays here; colors and light sensor live in one controller. */
public class MainActivity extends AppCompatActivity {
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 101;

    private TextView tvUserName, tvStatus, tvGpsStatus, tvGpsLat, tvGpsLon;
    private TextView tvGpsAltitude, tvGpsAccuracy, tvGpsTime, tvLightStatus;
    private LinearLayout layoutGpsDetails;
    private Button btnScan, btnCreateTeam, btnGetLocation, btnOpenMap;
    private Button btnToggleTheme, btnAutoTheme;

    private Participant currentUser;
    private TeamManager teamManager;
    private Team currentTeam;
    private ParticipantRepository repository;
    private AdaptiveThemeController themeController;
    private int roleStatusColor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvUserName = findViewById(R.id.tvUserName);
        tvStatus = findViewById(R.id.tvStatus);
        tvGpsStatus = findViewById(R.id.tvGpsStatus);
        tvGpsLat = findViewById(R.id.tvGpsLat);
        tvGpsLon = findViewById(R.id.tvGpsLon);
        tvGpsAltitude = findViewById(R.id.tvGpsAltitude);
        tvGpsAccuracy = findViewById(R.id.tvGpsAccuracy);
        tvGpsTime = findViewById(R.id.tvGpsTime);
        tvLightStatus = findViewById(R.id.tvLightStatus);
        layoutGpsDetails = findViewById(R.id.layoutGpsDetails);

        btnScan = findViewById(R.id.btnScan);
        btnCreateTeam = findViewById(R.id.btnCreateTeam);
        btnGetLocation = findViewById(R.id.btnGetLocation);
        btnOpenMap = findViewById(R.id.btnOpenMap);
        btnToggleTheme = findViewById(R.id.btnToggleTheme);
        btnAutoTheme = findViewById(R.id.btnAutoTheme);

        teamManager = new TeamManager();
        repository = new InMemoryParticipantRepository();
        LocalProfileStore profileStore = new LocalProfileStore(this);
        currentUser = new Participant(profileStore.getOrCreateId(), profileStore.getDisplayName());
        tvUserName.setText(profileStore.hasDisplayName() ? currentUser.getName() : "Ustaw profil");
        tvUserName.setOnClickListener(v -> { LocalProfileStore ps = new LocalProfileStore(this); android.widget.EditText et = new android.widget.EditText(this); et.setText(currentUser.getName()); new android.app.AlertDialog.Builder(this).setTitle("Twoja nazwa").setView(et).setPositiveButton("Zapisz", (d, w) -> { ps.setDisplayName(et.getText().toString()); Role r = currentUser.getRole(); currentUser = new Participant(ps.getOrCreateId(), ps.getDisplayName()); currentUser.setRole(r); tvUserName.setText(profileStore.hasDisplayName() ? currentUser.getName() : "Ustaw profil"); }).setNegativeButton("Anuluj", null).show(); });
        tvUserName.setOnLongClickListener(v -> { android.widget.EditText et = new android.widget.EditText(this); et.setHint("optifind://join?team=..."); new android.app.AlertDialog.Builder(this).setTitle("Dołącz").setView(et).setPositiveButton("OK", (d, w) -> { if (TeamSession.joinFromUri(et.getText().toString(), currentUser.getId(), currentUser.getName())) startActivity(new Intent(this, MapActivity.class)); }).setNegativeButton("Anuluj", null).show(); return true; });
        btnCreateTeam.setEnabled(profileStore.hasDisplayName());

        // Restore only MainActivity's business state. Theme state is shared by
        // AdaptiveThemeController between MainActivity, MapActivity and the team.
        if (savedInstanceState != null) {
            Role savedRole = (Role) savedInstanceState.getSerializable("user_role");
            if (savedRole != null) currentUser.setRole(savedRole);
            String savedTeamName = savedInstanceState.getString("team_name");
            if (savedTeamName != null) {
                currentTeam = teamManager.createTeam(savedTeamName, currentUser);
            }
            if (savedInstanceState.getBoolean("gps_has_data", false)) {
                tvGpsLat.setText(savedInstanceState.getString("gps_lat", "---"));
                tvGpsLon.setText(savedInstanceState.getString("gps_lon", "---"));
                tvGpsAltitude.setText(savedInstanceState.getString("gps_altitude", "---"));
                tvGpsAccuracy.setText(savedInstanceState.getString("gps_accuracy", "---"));
                tvGpsTime.setText(savedInstanceState.getString("gps_time", "---"));
                tvGpsStatus.setVisibility(View.GONE);
                layoutGpsDetails.setVisibility(View.VISIBLE);
            }
        }
        btnCreateTeam.setEnabled(currentUser.getRole() == Role.DOWODCA && currentTeam == null);
        updateUserRoleUI();

        // One theme engine, shared with the other two activities.
        themeController = new AdaptiveThemeController(this, findViewById(R.id.main));
        themeController.bindSensorStatus(tvLightStatus);
        themeController.bindAutoButton(btnAutoTheme);
        themeController.bindRoleStatus(tvStatus, roleStatusColor);

        btnToggleTheme.setOnClickListener(v -> {
            themeController.toggleManualTheme();
            Toast.makeText(this, "Motyw ręczny (czujnik automatyczny wyłączony)",
                    Toast.LENGTH_SHORT).show();
        });
        btnAutoTheme.setOnClickListener(v -> {
            themeController.toggleAutoMode();
            Toast.makeText(this, themeController.isAutoEnabled() ?
                    "Automatyczny motyw włączony" : "Automatyczny motyw wyłączony",
                    Toast.LENGTH_SHORT).show();
        });

        BiometricAuthSource biometric = new BiometricAuthSource(this);
        btnScan.setOnClickListener(v -> biometric.authenticate(new BiometricAuthSource.AuthCallback() {
            @Override
            public void onSuccess() {
                currentUser.setRole(Role.DOWODCA);
                updateUserRoleUI();
                btnCreateTeam.setEnabled(true);
                Toast.makeText(MainActivity.this, "Uwierzytelniono pomyślnie!",
                        Toast.LENGTH_SHORT).show();
            }
            @Override
            public void onError(String error) {
                Toast.makeText(MainActivity.this, "Błąd biometrii: " + error,
                        Toast.LENGTH_SHORT).show();
            }
        }));

        btnGetLocation.setOnClickListener(v -> fetchLocation());
        btnCreateTeam.setOnClickListener(v -> {
            if (currentUser.getRole() == Role.DOWODCA) {
                currentTeam = teamManager.createTeam("Zespół", currentUser);
                TeamSession.teamId = TeamSession.newTeamCode();
                TeamSession.governance = new TeamGovernance(TeamSession.teamId, 1, currentUser.getId(), null, TeamGovernance.AiMode.MODERATED, currentUser.getId(), System.currentTimeMillis());
                TeamSession.transport = new com.szukajmysie.service.MqttSyncTransport(TeamSession.brokerUri, TeamSession.teamId, currentUser.getId(), currentUser.getName());
                TeamSession.transport.connect();
                repository.save(currentUser);
                Toast.makeText(this, "Zespół utworzony!", Toast.LENGTH_LONG).show();
                updateUserRoleUI();
                btnCreateTeam.setEnabled(profileStore.hasDisplayName());
                startActivity(new Intent(this, TeamListActivity.class));
            }
        });
        btnOpenMap.setOnClickListener(v ->
                startActivity(new Intent(this, MapActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        themeController.onResume();
    }

    @Override
    protected void onPause() {
        themeController.onPause();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        themeController.close();
        super.onDestroy();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (currentUser != null) outState.putSerializable("user_role", currentUser.getRole());
        if (currentTeam != null) outState.putString("team_name", currentTeam.getName());
        if (layoutGpsDetails != null && layoutGpsDetails.getVisibility() == View.VISIBLE) {
            outState.putBoolean("gps_has_data", true);
            outState.putString("gps_lat", tvGpsLat.getText().toString());
            outState.putString("gps_lon", tvGpsLon.getText().toString());
            outState.putString("gps_altitude", tvGpsAltitude.getText().toString());
            outState.putString("gps_accuracy", tvGpsAccuracy.getText().toString());
            outState.putString("gps_time", tvGpsTime.getText().toString());
        }
    }

    /** Role colors still come from your original color resources. */
    private void updateUserRoleUI() {
        if (currentTeam != null) {
            tvStatus.setText("LIDER ZESPOŁU (" + currentTeam.getName() + ")");
            roleStatusColor = ContextCompat.getColor(this, R.color.status_team_leader);
        } else if (currentUser.getRole() == Role.DOWODCA) {
            tvStatus.setText("LIDER (Dowódca)");
            roleStatusColor = ContextCompat.getColor(this, R.color.status_leader);
        } else {
            tvStatus.setText("Zwykły Uczestnik");
            roleStatusColor = ContextCompat.getColor(this, R.color.status_participant);
        }
        tvStatus.setTextColor(roleStatusColor);
        if (themeController != null) themeController.bindRoleStatus(tvStatus, roleStatusColor);
    }

    private void fetchLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION},
                    LOCATION_PERMISSION_REQUEST_CODE);
            return;
        }

        LocationManager locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);
        if (locationManager == null) {
            Toast.makeText(this, "Usługa lokalizacji jest niedostępna.", Toast.LENGTH_SHORT).show();
            return;
        }

        Location location = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
        if (location == null) {
            location = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
        }

        if (location != null) {
            displayLocationDetails(location);
            Toast.makeText(this, "Lokalizacja pobrana pomyślnie!", Toast.LENGTH_SHORT).show();
        } else {
            tvGpsStatus.setText("Brak sygnału GPS. Upewnij się, że lokalizacja w telefonie jest włączona.");
            tvGpsStatus.setVisibility(View.VISIBLE);
            Toast.makeText(this, "Brak zapisanego sygnału GPS. Spróbuj za chwilę...", Toast.LENGTH_SHORT).show();
        }
    }

    private void displayLocationDetails(Location location) {
        double lat = location.getLatitude();
        double lon = location.getLongitude();

        String latDirection = lat >= 0 ? "N" : "S";
        String lonDirection = lon >= 0 ? "E" : "W";

        tvGpsLat.setText(String.format(Locale.getDefault(), "%.6f° %s", Math.abs(lat), latDirection));
        tvGpsLon.setText(String.format(Locale.getDefault(), "%.6f° %s", Math.abs(lon), lonDirection));

        if (location.hasAltitude()) {
            tvGpsAltitude.setText(String.format(Locale.getDefault(), "%.1f m n.p.m.", location.getAltitude()));
        } else {
            tvGpsAltitude.setText("Brak danych");
        }

        if (location.hasAccuracy()) {
            tvGpsAccuracy.setText(String.format(Locale.getDefault(), "± %.1f m (%s)", location.getAccuracy(), location.getProvider()));
        } else {
            tvGpsAccuracy.setText("Niedostępna (" + location.getProvider() + ")");
        }

        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss (dd.MM.yyyy)", Locale.getDefault());
        String timeStr = sdf.format(new Date(location.getTime()));
        tvGpsTime.setText(timeStr);

        tvGpsStatus.setVisibility(View.GONE);
        layoutGpsDetails.setVisibility(View.VISIBLE);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                fetchLocation();
            } else {
                Toast.makeText(this, "Wymagane uprawnienie do pobrania lokalizacji GPS.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void pickMinDist(LocalProfileStore ps) {
        String[] dOpts = {"Auto", "20 m", "50 m", "150 m", "500 m", "wlasny..."};
        double[] dVals = {0, 20, 50, 150, 500};
        new android.app.AlertDialog.Builder(this).setTitle("Prog dystansu").setItems(dOpts, (d, i) -> {
            if (i < dVals.length) { ps.setMinDistMeters(dVals[i]); return; }
            android.widget.EditText et = new android.widget.EditText(this);
            et.setHint("metry (0 = auto)");
            new android.app.AlertDialog.Builder(this).setTitle("Wlasny prog (m)").setView(et)
                .setPositiveButton("OK", (d2, w2) -> { try { ps.setMinDistMeters(Double.parseDouble(et.getText().toString().trim())); } catch (Exception ignored) {} }).show();
        }).show();
    }
}