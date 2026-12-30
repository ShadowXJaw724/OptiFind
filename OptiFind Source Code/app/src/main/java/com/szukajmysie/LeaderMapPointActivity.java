package com.szukajmysie;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.szukajmysie.data.ParticipantRepository;
import com.szukajmysie.data.SharedPreferencesParticipantRepository;
import com.szukajmysie.data.SharedPreferencesTeamMapPointRepository;
import com.szukajmysie.data.TeamMapPointManager;
import com.szukajmysie.model.GeoPosition;
import com.szukajmysie.model.Participant;
import com.szukajmysie.model.Role;
import com.szukajmysie.model.TeamMapPoint;
import com.szukajmysie.model.TeamMapPointType;

import org.osmdroid.api.IMapController;
import org.osmdroid.config.Configuration;
import org.osmdroid.events.MapEventsReceiver;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.MapEventsOverlay;
import org.osmdroid.views.overlay.Marker;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class LeaderMapPointActivity extends AppCompatActivity {

    private static final String TEAM_ID = "team_alpha";
    private static final String CURRENT_USER_ID = "1";

    private MapView pickerMapView;
    private EditText etLat, etLon, etTitle, etDesc;
    private Spinner spType, spTargetParticipant;
    private ListView lvPoints;
    private Marker selectedMarker;

    private ParticipantRepository participantRepository;
    private TeamMapPointManager pointManager;
    private Participant currentActor;
    private List<Participant> allParticipants = new ArrayList<>();
    private List<TeamMapPoint> currentPoints = new ArrayList<>();
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Configuration.getInstance().setUserAgentValue(getPackageName());
        Configuration.getInstance().load(getApplicationContext(), getPreferences(MODE_PRIVATE));
                android.widget.ScrollView scroll = new android.widget.ScrollView(this);
        android.widget.LinearLayout root = new android.widget.LinearLayout(this);
        root.setOrientation(android.widget.LinearLayout.VERTICAL);
        root.setPadding(32, 32, 32, 32);
        scroll.addView(root);

        android.widget.TextView tvHeader = new android.widget.TextView(this);
        tvHeader.setText("Wyznaczanie Miejsc Szczególnych (Lider)");
        tvHeader.setTextSize(20f);
        root.addView(tvHeader);

        android.widget.TextView tvHint = new android.widget.TextView(this);
        tvHint.setText("Dotknij miejsca na mapie, aby ustawić współrzędne:");
        root.addView(tvHint);

        pickerMapView = new org.osmdroid.views.MapView(this);
        pickerMapView.setLayoutParams(new android.widget.LinearLayout.LayoutParams(android.view.ViewGroup.LayoutParams.MATCH_PARENT, 560));
        root.addView(pickerMapView);

        android.widget.LinearLayout rowCoords = new android.widget.LinearLayout(this);
        rowCoords.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        etLat = new android.widget.EditText(this); etLat.setHint("Lat"); etLat.setText("52.229700");
        etLat.setLayoutParams(new android.widget.LinearLayout.LayoutParams(0, android.view.ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        etLon = new android.widget.EditText(this); etLon.setHint("Lon"); etLon.setText("21.012200");
        etLon.setLayoutParams(new android.widget.LinearLayout.LayoutParams(0, android.view.ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        android.widget.Button btnUseMyGps = new android.widget.Button(this); btnUseMyGps.setText("Mój GPS");
        rowCoords.addView(etLat); rowCoords.addView(etLon); rowCoords.addView(btnUseMyGps);
        root.addView(rowCoords);

        spType = new android.widget.Spinner(this); root.addView(spType);
        spTargetParticipant = new android.widget.Spinner(this); spTargetParticipant.setVisibility(android.view.View.GONE); root.addView(spTargetParticipant);
        etTitle = new android.widget.EditText(this); etTitle.setHint("Tytuł punktu (np. Zbiórka / Miejsce zdarzenia)"); root.addView(etTitle);
        etDesc = new android.widget.EditText(this); etDesc.setHint("Opis / instrukcje dla zespołu"); root.addView(etDesc);
        android.widget.Button btnSave = new android.widget.Button(this); btnSave.setText("Zapisz i opublikuj punkt na mapie"); root.addView(btnSave);

        android.widget.TextView tvListLbl = new android.widget.TextView(this);
        tvListLbl.setText("Aktywne punkty szczególne (dotknij, aby usunąć):");
        root.addView(tvListLbl);

        lvPoints = new android.widget.ListView(this);
        lvPoints.setLayoutParams(new android.widget.LinearLayout.LayoutParams(android.view.ViewGroup.LayoutParams.MATCH_PARENT, 420));
        root.addView(lvPoints);

        setContentView(scroll);

                participantRepository = new SharedPreferencesParticipantRepository(this);
        pointManager = new TeamMapPointManager(new SharedPreferencesTeamMapPointRepository(this));
        currentActor = participantRepository.findById(CURRENT_USER_ID);
        if (currentActor == null) { currentActor = new Participant(CURRENT_USER_ID, "Jan Kowalski"); }
        currentActor.setRole(Role.DOWODCA);
        currentActor.setTeamId(TEAM_ID);
        participantRepository.save(currentActor);
        setupPickerMap();
        setupSpinners();
        refreshPointsList();

        btnUseMyGps.setOnClickListener(v -> {
            Participant me = participantRepository.findById(CURRENT_USER_ID);
            if (me != null && me.getPosition() != null) {
                updateSelectedCoordinates(me.getPosition().getLatitude(), me.getPosition().getLongitude(), true);
                Toast.makeText(this, "Ustawiono Twoją pozycję GPS", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Brak zapisanego GPS - kliknij na mapie lub pobierz GPS na ekranie głównym", Toast.LENGTH_SHORT).show();
            }
        });

        btnSave.setOnClickListener(v -> saveNewPoint());

        lvPoints.setOnItemClickListener((parent, view, position, id) -> {
            TeamMapPoint selected = currentPoints.get(position);
            new AlertDialog.Builder(this)
                    .setTitle(selected.getTitle())
                    .setMessage("Typ: " + selected.getType().getLabel() + "\nOpis: " + selected.getDescription() + "\n\nCzy usunąć ten punkt z mapy?")
                    .setPositiveButton("Usuń punkt", (d, w) -> {
                        pointManager.deletePoint(currentActor != null ? currentActor : new Participant("1", "Lider"), TEAM_ID, selected.getId());
                        refreshPointsList();
                        Toast.makeText(this, "Usunięto punkt", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Anuluj", null)
                    .show();
        });
    }

    private void setupPickerMap() {
        java.io.File osmdroidBase = new java.io.File(getCacheDir(), "osmdroid");
        java.io.File osmdroidTiles = new java.io.File(osmdroidBase, "tiles");
        osmdroidTiles.mkdirs();
        Configuration.getInstance().setOsmdroidBasePath(osmdroidBase);
        Configuration.getInstance().setOsmdroidTileCache(osmdroidTiles);
        pickerMapView.setTileSource(TileSourceFactory.MAPNIK);
        pickerMapView.setMultiTouchControls(true);
        pickerMapView.setLayerType(android.view.View.LAYER_TYPE_SOFTWARE, null);
        IMapController controller = pickerMapView.getController();
        controller.setZoom(15.0);

        double startLat = 52.2297, startLon = 21.0122;
        if (currentActor != null && currentActor.getPosition() != null) {
            startLat = currentActor.getPosition().getLatitude();
            startLon = currentActor.getPosition().getLongitude();
        }
        updateSelectedCoordinates(startLat, startLon, true);

        MapEventsReceiver receiver = new MapEventsReceiver() {
            @Override
            public boolean singleTapConfirmedHelper(GeoPoint p) {
                updateSelectedCoordinates(p.getLatitude(), p.getLongitude(), false);
                return true;
            }
            @Override
            public boolean longPressHelper(GeoPoint p) {
                updateSelectedCoordinates(p.getLatitude(), p.getLongitude(), false);
                return true;
            }
        };
        pickerMapView.getOverlays().add(0, new MapEventsOverlay(receiver));
    }

    private void updateSelectedCoordinates(double lat, double lon, boolean centerMap) {
        etLat.setText(String.format(Locale.US, "%.6f", lat));
        etLon.setText(String.format(Locale.US, "%.6f", lon));
        GeoPoint gp = new GeoPoint(lat, lon);
        if (selectedMarker == null) {
            selectedMarker = new Marker(pickerMapView);
            selectedMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
            selectedMarker.setTitle("Wybrany punkt");
            pickerMapView.getOverlays().add(selectedMarker);
        }
        selectedMarker.setPosition(gp);
        if (centerMap) pickerMapView.getController().setCenter(gp);
        pickerMapView.invalidate();
    }

    private void setupSpinners() {
        TeamMapPointType[] types = TeamMapPointType.values();
        List<String> labels = new ArrayList<>();
        for (TeamMapPointType t : types) labels.add(t.getLabel());
        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, labels);
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spType.setAdapter(typeAdapter);

        allParticipants = participantRepository.findByTeam("dowolny_id");
        List<String> names = new ArrayList<>();
        for (Participant p : allParticipants) names.add(p.getName() + " (ID: " + p.getId() + ")");
        if (names.isEmpty()) names.add("Jan Kowalski (ID: 1)");
        ArrayAdapter<String> partAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, names);
        partAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spTargetParticipant.setAdapter(partAdapter);

        spType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                TeamMapPointType selectedType = TeamMapPointType.values()[pos];
                spTargetParticipant.setVisibility(selectedType.requiresParticipant() ? View.VISIBLE : View.GONE);
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void saveNewPoint() {
        try {
            double lat = Double.parseDouble(etLat.getText().toString().trim().replace(",", "."));
            double lon = Double.parseDouble(etLon.getText().toString().trim().replace(",", "."));
            TeamMapPointType type = TeamMapPointType.values()[spType.getSelectedItemPosition()];
            String title = etTitle.getText().toString().trim();
            if (title.isEmpty()) title = type.getLabel();
            String desc = etDesc.getText().toString().trim();

            String targetId = null;
            if (type.requiresParticipant()) {
                int idx = spTargetParticipant.getSelectedItemPosition();
                targetId = (!allParticipants.isEmpty() && idx < allParticipants.size()) ? allParticipants.get(idx).getId() : CURRENT_USER_ID;
            }

            GeoPosition pos = new GeoPosition(lat, lon, System.currentTimeMillis());
            TeamMapPoint point = new TeamMapPoint(UUID.randomUUID().toString(), pos, type, title, desc, (currentActor != null ? currentActor.getId() : "1"), targetId, new Date(System.currentTimeMillis() + 86400000L));
            if (pointManager.addPoint(currentActor != null ? currentActor : new Participant("1", "Lider"), TEAM_ID, point)) {
                etTitle.setText("");
                etDesc.setText("");
                refreshPointsList();
                Toast.makeText(this, "Opublikowano punkt: " + title, Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Brak uprawnień Lidera do dodania punktu", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Błędne dane punktu: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void refreshPointsList() {
        currentPoints = pointManager.getTeamPoints(TEAM_ID);
        List<String> items = new ArrayList<>();
        for (TeamMapPoint p : currentPoints) {
            items.add("[" + p.getType().getLabel() + "] " + p.getTitle() + "\n" +
                    String.format(Locale.US, "GPS: %.5f, %.5f", p.getPosition().getLatitude(), p.getPosition().getLongitude()) +
                    (p.getDescription().isEmpty() ? "" : " | " + p.getDescription()));
        }
        lvPoints.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, items));
    }

    @Override protected void onResume() { super.onResume(); if (pickerMapView != null) pickerMapView.onResume(); }
    @Override protected void onPause() { if (pickerMapView != null) pickerMapView.onPause(); super.onPause(); }
}