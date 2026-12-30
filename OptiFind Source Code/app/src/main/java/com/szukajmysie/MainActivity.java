package com.szukajmysie;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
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

import com.szukajmysie.data.ParticipantRepository;
import com.szukajmysie.data.SharedPreferencesParticipantRepository;
import com.szukajmysie.model.GeoPosition;
import com.szukajmysie.model.Participant;
import com.szukajmysie.model.Role;
import com.szukajmysie.model.Team;
import com.szukajmysie.sensor.AccelerometerSource;
import com.szukajmysie.sensor.BarometerSource;
import com.szukajmysie.sensor.BatterySource;
import com.szukajmysie.sensor.BiometricAuthSource;
import com.szukajmysie.sensor.CompassSource;
import com.szukajmysie.sensor.GpsSource;
import com.szukajmysie.sensor.GyroscopeSource;
import com.szukajmysie.sensor.NetworkSignalSource;
import com.szukajmysie.sensor.SensorRegistry;
import com.szukajmysie.service.DeviceStateProvider;
import com.szukajmysie.service.LocationService;
import com.szukajmysie.service.SyncService;
import com.szukajmysie.service.TeamManager;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1001;
    private static final String CURRENT_USER_ID = "1";
    private static final String DEFAULT_TEAM_ID = "team_alpha";

    private ParticipantRepository participantRepository;
    private TeamManager teamManager;
    private LocationService locationService;
    private SyncService syncService;
    private DeviceStateProvider deviceStateProvider;
    private SensorRegistry sensorRegistry;
    private BiometricAuthSource biometricAuthSource;
    private AdaptiveThemeController themeController;
    private LocationManager locationManager;
    private Participant currentUser;

    private TextView tvUserName, tvStatus, tvGpsStatus, tvLightStatus;
    private LinearLayout layoutGpsDetails;
    private TextView tvGpsLat, tvGpsLon, tvGpsAltitude, tvGpsAccuracy, tvGpsTime;
    private Button btnGetLocation, btnScan, btnCreateTeam, btnLeaderDashboard, btnOpenMap, btnOpenCompass, btnToggleTheme, btnAutoTheme;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        participantRepository = new SharedPreferencesParticipantRepository(this);
        teamManager = new TeamManager(participantRepository);
        locationService = new LocationService(this);
        syncService = new SyncService();
        deviceStateProvider = new DeviceStateProvider(this);
        biometricAuthSource = new BiometricAuthSource(this);
        locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);

        initSensorRegistry();
        initViews();
        loadOrCreateCurrentUser();
        setupThemeController();
        setupServices();
        setupListeners();
    }

    private void initSensorRegistry() {
        sensorRegistry = new SensorRegistry();
        sensorRegistry.register(new GpsSource());
        sensorRegistry.register(new AccelerometerSource());
        sensorRegistry.register(new BarometerSource());
        sensorRegistry.register(new CompassSource());
        sensorRegistry.register(new GyroscopeSource());
        sensorRegistry.register(new BatterySource(this));
        sensorRegistry.register(new NetworkSignalSource(this));
        sensorRegistry.register(biometricAuthSource);
    }

    private void initViews() {
        tvUserName = findViewById(R.id.tvUserName);
        tvStatus = findViewById(R.id.tvStatus);
        tvGpsStatus = findViewById(R.id.tvGpsStatus);
        layoutGpsDetails = findViewById(R.id.layoutGpsDetails);
        tvGpsLat = findViewById(R.id.tvGpsLat);
        tvGpsLon = findViewById(R.id.tvGpsLon);
        tvGpsAltitude = findViewById(R.id.tvGpsAltitude);
        tvGpsAccuracy = findViewById(R.id.tvGpsAccuracy);
        tvGpsTime = findViewById(R.id.tvGpsTime);
        tvLightStatus = findViewById(R.id.tvLightStatus);
        btnGetLocation = findViewById(R.id.btnGetLocation);
        btnScan = findViewById(R.id.btnScan);
        btnCreateTeam = findViewById(R.id.btnCreateTeam);
        btnLeaderDashboard = findViewById(R.id.btnLeaderDashboard);
        btnOpenMap = findViewById(R.id.btnOpenMap);
        btnOpenCompass = findViewById(R.id.btnOpenCompass);
        btnToggleTheme = findViewById(R.id.btnToggleTheme);
        btnAutoTheme = findViewById(R.id.btnAutoTheme);
    }

    private void loadOrCreateCurrentUser() {
        currentUser = participantRepository.findById(CURRENT_USER_ID);
        if (currentUser == null) {
            currentUser = new Participant(CURRENT_USER_ID, "Jan Kowalski");
            currentUser.setRole(Role.UCZESTNIK);
            currentUser.setTeamId(DEFAULT_TEAM_ID);
        }
        refreshDeviceTelemetry();
        participantRepository.save(currentUser);
        updateUserProfileUi();
        if (currentUser.getPosition() != null) {
            showSavedPosition(currentUser.getPosition());
        }
    }

    private void refreshDeviceTelemetry() {
        currentUser.setBatteryLevel(deviceStateProvider.getBatteryLevel());
        currentUser.setConnectionState(deviceStateProvider.getConnectionState());
    }

    private void updateUserProfileUi() {
        int bat = deviceStateProvider.getBatteryLevel();
        String conn = deviceStateProvider.getConnectionState() != null ? deviceStateProvider.getConnectionState().name() : "BRAK";
        tvUserName.setText(currentUser.getName() + " (" + bat + "%, " + conn + ")");

        if (currentUser.getRole() == Role.DOWODCA) {
            tvStatus.setText("Dowódca (Lider)");
            int c = ContextCompat.getColor(this, R.color.primary);
            tvStatus.setTextColor(c);
            if (themeController != null) themeController.bindRoleStatus(tvStatus, c);
        } else {
            tvStatus.setText("Zwykły Uczestnik");
            int c = ContextCompat.getColor(this, R.color.status_participant);
            tvStatus.setTextColor(c);
            if (themeController != null) themeController.bindRoleStatus(tvStatus, c);
        }
    }

    private void setupThemeController() {
        themeController = new AdaptiveThemeController(this, findViewById(R.id.main));
        themeController.bindSensorStatus(tvLightStatus);
        themeController.bindAutoButton(btnAutoTheme);
        updateUserProfileUi();
    }
    private void setupServices() {
        syncService.connect();
        locationService.setPositionListener(position -> runOnUiThread(() -> {
            currentUser.setPosition(position);
            refreshDeviceTelemetry();
            participantRepository.save(currentUser);
            syncService.publishState(currentUser);
            showSavedPosition(position);
        }));
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            locationService.startTracking();
        }
    }

    private void setupListeners() {
        btnGetLocation.setOnClickListener(v -> requestGpsLocation());

        btnScan.setOnClickListener(v -> biometricAuthSource.authenticate(new BiometricAuthSource.AuthCallback() {
            @Override
            public void onSuccess() {
                currentUser.setRole(Role.DOWODCA);
                Team team = teamManager.createTeam("Zespół Ratunkowy Alpha", currentUser);
                currentUser.setTeamId(team.getId());
                refreshDeviceTelemetry();
                participantRepository.save(currentUser);
                syncService.publishState(currentUser);
                updateUserProfileUi();
                Toast.makeText(MainActivity.this, "Zweryfikowano! Utworzono zespół i nadano rolę Lidera.", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(String error) {
                Toast.makeText(MainActivity.this, "Błąd biometrii: " + error, Toast.LENGTH_SHORT).show();
            }
        }));

        btnCreateTeam.setOnClickListener(v -> startActivity(new Intent(this, TeamListActivity.class)));
        btnLeaderDashboard.setOnClickListener(v -> startActivity(new Intent(this, LeaderDashboardActivity.class)));
        btnOpenMap.setOnClickListener(v -> startActivity(new Intent(this, MapActivity.class)));
        btnOpenCompass.setOnClickListener(v -> startActivity(new Intent(this, CompassActivity.class)));
        btnToggleTheme.setOnClickListener(v -> themeController.toggleManualTheme());
        btnAutoTheme.setOnClickListener(v -> themeController.toggleAutoMode());
    }

    private void requestGpsLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION}, LOCATION_PERMISSION_REQUEST_CODE);
            return;
        }
        locationService.startTracking();
        tvGpsStatus.setText("Pobieranie pozycji GPS...");
        try {
            Location lastKnown = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
                    ? locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                    : locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
            if (lastKnown != null) updateLocationUi(lastKnown);
            String provider = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) ? LocationManager.GPS_PROVIDER : LocationManager.NETWORK_PROVIDER;
            locationManager.requestSingleUpdate(provider, new LocationListener() {
                @Override
                public void onLocationChanged(@NonNull Location location) { updateLocationUi(location); }
            }, getMainLooper());
        } catch (Exception e) {
            tvGpsStatus.setText("Błąd odczytu GPS: " + e.getMessage());
        }
    }

    private void showSavedPosition(GeoPosition pos) {
        tvGpsStatus.setVisibility(View.GONE);
        layoutGpsDetails.setVisibility(View.VISIBLE);
        tvGpsLat.setText(String.format(Locale.US, "%.6f", pos.getLatitude()));
        tvGpsLon.setText(String.format(Locale.US, "%.6f", pos.getLongitude()));
        tvGpsTime.setText(new SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(new Date(pos.getTimestamp())));
    }

    private void updateLocationUi(Location location) {
        tvGpsStatus.setVisibility(View.GONE);
        layoutGpsDetails.setVisibility(View.VISIBLE);
        tvGpsLat.setText(String.format(Locale.US, "%.6f", location.getLatitude()));
        tvGpsLon.setText(String.format(Locale.US, "%.6f", location.getLongitude()));
        tvGpsAltitude.setText(String.format(Locale.US, "%.1f m", location.getAltitude()));
        tvGpsAccuracy.setText(String.format(Locale.US, "%.1f m", location.getAccuracy()));
        tvGpsTime.setText(new SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(new Date(location.getTime())));

        currentUser.setPosition(new GeoPosition(location.getLatitude(), location.getLongitude(), location.getTime()));
        refreshDeviceTelemetry();
        participantRepository.save(currentUser);
        syncService.publishState(currentUser);
        updateUserProfileUi();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            requestGpsLocation();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (themeController != null) themeController.onResume();
        if (sensorRegistry != null) sensorRegistry.startAll();
        updateUserProfileUi();
    }

    @Override
    protected void onPause() {
        if (sensorRegistry != null) sensorRegistry.stopAll();
        if (themeController != null) themeController.onPause();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        if (locationService != null) locationService.stopTracking();
        if (syncService != null) syncService.disconnect();
        if (themeController != null) themeController.close();
        super.onDestroy();
    }
}