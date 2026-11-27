package com.szukajmysie;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.szukajmysie.data.ParticipantRepository;
import com.szukajmysie.data.SharedPreferencesParticipantRepository;
import com.szukajmysie.data.SharedPreferencesTeamMapPointRepository;
import com.szukajmysie.data.TeamMapPointManager;
import com.szukajmysie.model.GeoPosition;
import com.szukajmysie.model.Participant;
import com.szukajmysie.model.Resource;
import com.szukajmysie.model.Role;
import com.szukajmysie.model.TeamMapPoint;
import com.szukajmysie.service.LocationService;

import org.osmdroid.api.IMapController;
import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MapActivity extends AppCompatActivity {

    private static final String TEAM_ID = "team_alpha";
    private static final String CURRENT_USER_ID = "1";

    private MapView osmMapView;
    private TextView tvMapStatus;
    private Button btnRefreshMap;
    private AdaptiveThemeController themeController;

    private LocationService locationService;
    private ParticipantRepository participantRepository;
    private TeamMapPointManager pointManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        File osmdroidBase = new File(getCacheDir(), "osmdroid");
        File osmdroidTiles = new File(osmdroidBase, "tiles");
        osmdroidTiles.mkdirs();
        Configuration.getInstance().setOsmdroidBasePath(osmdroidBase);
        Configuration.getInstance().setOsmdroidTileCache(osmdroidTiles);
        Configuration.getInstance().setUserAgentValue("OptiFindApp/1.0 (" + getPackageName() + ")");
        Configuration.getInstance().load(getApplicationContext(), getPreferences(MODE_PRIVATE));

        setContentView(R.layout.activity_map);
        setTitle("Mapa Operacyjna - OptiFind");

        osmMapView = findViewById(R.id.osmMapView);
        tvMapStatus = findViewById(R.id.tvMapStatus);
        btnRefreshMap = findViewById(R.id.btnRefreshMap);
        themeController = new AdaptiveThemeController(this, findViewById(R.id.mapRoot));

        osmMapView.setTileSource(TileSourceFactory.MAPNIK);
        osmMapView.setUseDataConnection(true);
        osmMapView.setMultiTouchControls(true);
        osmMapView.setLayerType(android.view.View.LAYER_TYPE_SOFTWARE, null);

        IMapController mapController = osmMapView.getController();
        mapController.setZoom(15.0);

        locationService = new LocationService(this);
        participantRepository = new SharedPreferencesParticipantRepository(this);
        pointManager = new TeamMapPointManager(new SharedPreferencesTeamMapPointRepository(this));

        Participant me = participantRepository.findById(CURRENT_USER_ID);
        GeoPoint startPoint = (me != null && me.getPosition() != null)
                ? new GeoPoint(me.getPosition().getLatitude(), me.getPosition().getLongitude())
                : new GeoPoint(52.2297, 21.0122);
        mapController.setCenter(startPoint);

        loadAllMarkersOnMap();

        locationService.setPositionListener(position -> runOnUiThread(() -> {
            tvMapStatus.setText(String.format(Locale.getDefault(), "GPS: %.5f, %.5f", position.getLatitude(), position.getLongitude()));
            mapController.setCenter(new GeoPoint(position.getLatitude(), position.getLongitude()));
        }));

        btnRefreshMap.setOnClickListener(v -> {
            loadAllMarkersOnMap();
            GeoPosition current = locationService.getCurrentPosition();
            if (current != null) {
                tvMapStatus.setText(String.format(Locale.getDefault(), "GPS: %.5f, %.5f", current.getLatitude(), current.getLongitude()));
                mapController.setCenter(new GeoPoint(current.getLatitude(), current.getLongitude()));
            }
            Toast.makeText(this, "Odświeżono uczestników i punkty Lidera", Toast.LENGTH_SHORT).show();
        });

        android.view.View btnAdd = findViewById(R.id.btnAddMapPoint); if (btnAdd != null) btnAdd.setOnClickListener(v -> startActivity(new Intent(this, LeaderMapPointActivity.class)));
        btnRefreshMap.setOnLongClickListener(v -> {
            startActivity(new Intent(this, LeaderMapPointActivity.class));
            return true;
        });
    }

    private void loadAllMarkersOnMap() {
        if (osmMapView == null) return;
        osmMapView.getOverlays().clear();

        List<Participant> participants = participantRepository.findByTeam("dowolny_id");
        for (Participant p : participants) {
            if (p.getPosition() == null) continue;
            Marker marker = new Marker(osmMapView);
            marker.setPosition(new GeoPoint(p.getPosition().getLatitude(), p.getPosition().getLongitude()));
            marker.setTitle((p.getRole() == Role.DOWODCA ? "LIDER: " : "UCZESTNIK: ") + p.getName());

            String skills = p.getSkills().isEmpty() ? "brak" : TextUtils.join(", ", p.getSkills());
            List<String> resList = new ArrayList<>();
            for (Resource r : p.getResources()) resList.add(r.getName() + " [" + r.getType() + "]");
            String resources = resList.isEmpty() ? "brak" : TextUtils.join(", ", resList);

            marker.setSnippet("Rola: " + p.getRole() + " | Bateria: " + p.getBatteryLevel() + "%\nUmiejętności: " + skills + "\nZasoby: " + resources);
            marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
            osmMapView.getOverlays().add(marker);
        }

        List<TeamMapPoint> teamPoints = pointManager.getTeamPoints(TEAM_ID);
        for (TeamMapPoint pt : teamPoints) {
            if (!pt.isActive()) continue;
            Marker pMarker = new Marker(osmMapView);
            pMarker.setPosition(new GeoPoint(pt.getPosition().getLatitude(), pt.getPosition().getLongitude()));
            pMarker.setTitle("[" + pt.getType().getLabel().toUpperCase() + "] " + pt.getTitle());
            pMarker.setSnippet(pt.getDescription().isEmpty() ? "Punkt wyznaczony przez Lidera" : pt.getDescription());
            pMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
            osmMapView.getOverlays().add(pMarker);
        }

        tvMapStatus.setText("Uczestnicy: " + participants.size() + " | Punkty Lidera: " + teamPoints.size() + " (przytrzymaj Odśwież, by dodać punkt)");
        osmMapView.invalidate();
    }

    @Override protected void onResume() { super.onResume(); if (osmMapView != null) osmMapView.onResume(); themeController.onResume(); locationService.startTracking(); loadAllMarkersOnMap(); }
    @Override protected void onPause() { super.onPause(); if (osmMapView != null) osmMapView.onPause(); locationService.stopTracking(); themeController.onPause(); }
    @Override protected void onDestroy() { themeController.close(); super.onDestroy(); }
}