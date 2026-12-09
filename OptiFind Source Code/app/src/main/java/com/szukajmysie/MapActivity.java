package com.szukajmysie;

import android.app.AlertDialog;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.szukajmysie.data.GroupAttentionPoint;
import com.szukajmysie.data.InMemoryParticipantRepository;
import com.szukajmysie.data.LocalProfileStore;
import com.szukajmysie.data.ParticipantRepository;
import com.szukajmysie.model.FixedPoint;
import com.szukajmysie.model.FixedPointType;
import com.szukajmysie.model.GeoPosition;
import com.szukajmysie.model.Participant;
import com.szukajmysie.model.Role;
import com.szukajmysie.service.LocationService;
import com.szukajmysie.util.NavigationIntents;

import org.osmdroid.api.IMapController;
import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.events.MapEventsReceiver;
import org.osmdroid.views.overlay.MapEventsOverlay;
import org.osmdroid.views.overlay.Marker;

import java.util.List;
import java.util.Locale;

public class MapActivity extends AppCompatActivity {

    private MapView osmMapView;
    private TextView tvMapStatus;
    private Button btnRefreshMap;
    private AdaptiveThemeController themeController;

    private final java.util.List<GroupAttentionPoint> attentionPoints = new java.util.ArrayList<>();
    private final com.szukajmysie.service.TelemetryGate telemetryGate = new com.szukajmysie.service.TelemetryGate();
    private final com.szukajmysie.util.VoiceNotePlayer voicePlayer = new com.szukajmysie.util.VoiceNotePlayer();
    private LocationService locationService;
    private ParticipantRepository participantRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Configuration.getInstance().load(getApplicationContext(), getPreferences(MODE_PRIVATE));

        setContentView(R.layout.activity_map);

        setTitle("Mapa Operacyjna - OptiFind");

        osmMapView = findViewById(R.id.osmMapView);
        tvMapStatus = findViewById(R.id.tvMapStatus);
        btnRefreshMap = findViewById(R.id.btnRefreshMap);
        themeController = new AdaptiveThemeController(this, findViewById(R.id.mapRoot));

        // Konfiguracja wydajnej mapy OSM
        osmMapView.setTileSource(TileSourceFactory.MAPNIK);
        osmMapView.setMultiTouchControls(true); // Obsługa multi-touch, gestów zoomu oraz touchpada / kółka myszy

        IMapController mapController = osmMapView.getController();
        mapController.setZoom(15.0);
        GeoPoint startPoint = new GeoPoint(49.6218, 20.6971);
        mapController.setCenter(startPoint);

        locationService = new LocationService(this);
        participantRepository = new InMemoryParticipantRepository();
        if (com.szukajmysie.data.TeamSession.transport == null) {
            long now = System.currentTimeMillis();
            Participant p1 = new Participant("ns-1", "Marek (Rynek)");
            p1.setRole(Role.DOWODCA);
            p1.setPosition(new GeoPosition(49.6216, 20.6970, now));
            p1.setBatteryLevel(86); p1.setConnectionState(com.szukajmysie.model.ConnectionState.ONLINE);
            p1.getSkills().add("move:pieszo"); p1.getSkills().add("koordynacja");
            participantRepository.save(p1);

            Participant p2 = new Participant("ns-2", "Kasia (Planty)");
            p2.setRole(Role.UCZESTNIK);
            p2.setPosition(new GeoPosition(49.6184, 20.6952, now - 45000));
            p2.setBatteryLevel(64); p2.setConnectionState(com.szukajmysie.model.ConnectionState.ONLINE);
            p2.getSkills().add("move:rower"); p2.getSkills().add("pierwsza pomoc");
            participantRepository.save(p2);

            Participant p3 = new Participant("ns-3", "Tomek (Zawada)");
            p3.setRole(Role.UCZESTNIK);
            p3.setPosition(new GeoPosition(49.6038, 20.7135, now - 180000));
            p3.setBatteryLevel(19); p3.setConnectionState(com.szukajmysie.model.ConnectionState.ONLINE);
            p3.getSkills().add("move:4x4"); p3.getSkills().add("transport");
            participantRepository.save(p3);

            Participant p4 = new Participant("ns-4", "Ola (Dunajec)");
            p4.setRole(Role.UCZESTNIK);
            p4.setPosition(new GeoPosition(49.6255, 20.6845, now - 420000));
            p4.setBatteryLevel(41); p4.setConnectionState(com.szukajmysie.model.ConnectionState.OFFLINE);
            p4.getSkills().add("move:kon"); p4.getSkills().add("zwiad");
            participantRepository.save(p4);
        }

        loadPointsLocal();
        loadParticipantsOnMap();
        if (com.szukajmysie.data.TeamSession.transport != null) com.szukajmysie.data.TeamSession.transport.setChatListener(m -> runOnUiThread(() -> { Toast.makeText(this, m.fromId + ": " + (m.text.isEmpty() ? "[glos]" : m.text), Toast.LENGTH_LONG).show(); if (!m.audioUrl.isEmpty()) voicePlayer.play(m.audioUrl); }));
        tvMapStatus.setClickable(true); tvMapStatus.setOnClickListener(v -> { String[] a = {"Dodaj obiekt / zdarzenie (srodek mapy)", "Dojdz do mnie (moja pozycja)"}; new AlertDialog.Builder(this).setTitle("Punkt na mapie").setItems(a, (d, i) -> { if (i == 0) { org.osmdroid.api.IGeoPoint mid = osmMapView.getMapCenter(); showAddPointDialog(new GeoPoint(mid.getLatitude(), mid.getLongitude())); } else { GeoPosition gp = locationService != null ? locationService.getCurrentPosition() : null; double lat = gp != null ? gp.getLatitude() : osmMapView.getMapCenter().getLatitude(); double lon = gp != null ? gp.getLongitude() : osmMapView.getMapCenter().getLongitude(); long now = System.currentTimeMillis(); FixedPoint fp = new FixedPoint("pt-" + now, new GeoPosition(lat, lon, now), FixedPointType.INNE, "Dojdz do mnie"); GroupAttentionPoint ap = new GroupAttentionPoint("pt-" + now, fp, "zbiorka", "Podejdz tutaj", new LocalProfileStore(this).getOrCreateId(), now); attentionPoints.add(ap); savePointsLocal(); addAttentionPoint(ap); if (com.szukajmysie.data.TeamSession.transport != null) com.szukajmysie.data.TeamSession.transport.publishPoint(ap); } }).show(); });
        tvMapStatus.setOnLongClickListener(v -> { String me = new LocalProfileStore(this).getOrCreateId(); String[] items = {"Przelacz AI (OFF/MODERATED)", "Przekaz liderstwo", "Zaproszenie", "Wiadomosc (zespol/DM)"}; new AlertDialog.Builder(this).setTitle("Zespol").setItems(items, (d, i) -> { if (i == 0 && com.szukajmysie.data.TeamSession.governance != null) { com.szukajmysie.model.TeamGovernance.AiMode next = com.szukajmysie.data.TeamSession.governance.getAiMode() == com.szukajmysie.model.TeamGovernance.AiMode.OFF ? com.szukajmysie.model.TeamGovernance.AiMode.MODERATED : com.szukajmysie.model.TeamGovernance.AiMode.OFF; com.szukajmysie.data.TeamSession.setAiMode(next, me); } else if (i == 1) { EditText et = new EditText(this); et.setHint("ID nowego lidera"); new AlertDialog.Builder(this).setTitle("Przekaz liderstwo").setView(et).setPositiveButton("OK", (d2, w2) -> com.szukajmysie.data.TeamSession.handoffLeader(et.getText().toString(), me)).show(); } else if (i == 2) { new AlertDialog.Builder(this).setTitle("Zaproszenie").setMessage(com.szukajmysie.data.TeamSession.inviteUri()).setPositiveButton("OK", null).show(); } else if (i == 3 && com.szukajmysie.data.TeamSession.transport != null) { LinearLayout b = new LinearLayout(this); b.setOrientation(LinearLayout.VERTICAL); EditText eTo = new EditText(this); eTo.setHint("ID odbiorcy (puste = wszyscy)"); b.addView(eTo); EditText eTx = new EditText(this); eTx.setHint("Tresc"); b.addView(eTx); new AlertDialog.Builder(this).setTitle("Wiadomosc").setView(b).setPositiveButton("Wyslij", (d2, w2) -> com.szukajmysie.data.TeamSession.transport.publishChat(new com.szukajmysie.data.TeamMessage("m-" + System.currentTimeMillis(), me, eTo.getText().toString().trim(), eTx.getText().toString(), "", 0, System.currentTimeMillis()))).show(); } }).show(); return true; });
        if (com.szukajmysie.data.TeamSession.transport != null) com.szukajmysie.data.TeamSession.transport.setSyncListener(list -> runOnUiThread(() -> { for (Participant x : list) participantRepository.save(x); loadPointsLocal();
        loadParticipantsOnMap(); }));
        if (com.szukajmysie.data.TeamSession.transport != null) com.szukajmysie.data.TeamSession.transport.setProposalListener(pr -> runOnUiThread(() -> new AlertDialog.Builder(this).setTitle("AI: " + pr.title).setMessage(pr.reason).setPositiveButton("Akceptuj", (d, w) -> { GroupAttentionPoint ap = com.szukajmysie.data.TeamSession.approvePointProposal(pr, new LocalProfileStore(this).getOrCreateId()); if (ap != null) { attentionPoints.removeIf(x -> x.id.equals(ap.id)); attentionPoints.add(ap); savePointsLocal(); addAttentionPoint(ap); } }).setNegativeButton("Odrzuć", null).show()));
        if (com.szukajmysie.data.TeamSession.transport != null) com.szukajmysie.data.TeamSession.transport.setPointListener(ap -> runOnUiThread(() -> { attentionPoints.removeIf(x -> x.id.equals(ap.id)); attentionPoints.add(ap); savePointsLocal(); addAttentionPoint(ap); }));

        locationService.setPositionListener(position -> runOnUiThread(() -> {
            // Keep UI changes on the UI thread even if LocationService calls back in background.
            tvMapStatus.setText(String.format(Locale.getDefault(), "GPS: %.4f, %.4f",
                    position.getLatitude(), position.getLongitude()));
            GeoPoint userPoint = new GeoPoint(position.getLatitude(), position.getLongitude());
            mapController.setCenter(userPoint);
            if (com.szukajmysie.data.TeamSession.transport != null) { LocalProfileStore lps = new LocalProfileStore(this); telemetryGate.setOverrideMeters(lps.getMinDistMeters()); Participant me = new Participant(lps.getOrCreateId(), lps.getDisplayName()); lps.applyTo(me); me.setPosition(position); if (telemetryGate.shouldSend(me, System.currentTimeMillis())) com.szukajmysie.data.TeamSession.transport.publishState(me); }
        }));

        btnRefreshMap.setOnClickListener(v -> {
            loadPointsLocal();
        loadParticipantsOnMap();
        if (com.szukajmysie.data.TeamSession.transport != null) com.szukajmysie.data.TeamSession.transport.setSyncListener(list -> runOnUiThread(() -> { for (Participant x : list) participantRepository.save(x); loadPointsLocal();
        loadParticipantsOnMap(); }));
            GeoPosition current = locationService.getCurrentPosition();
            if (current != null) {
                tvMapStatus.setText(String.format(Locale.getDefault(), "Zaktualizowano GPS: %.4f, %.4f", current.getLatitude(), current.getLongitude()));
                mapController.setCenter(new GeoPoint(current.getLatitude(), current.getLongitude()));
            } else {
                tvMapStatus.setText("GPS: Brak odczytu, wyświetlono pozycje zespołu.");
            }
            Toast.makeText(this, "Odświeżono mapę i pozycje członków", Toast.LENGTH_SHORT).show();
        });
    }

    private void loadParticipantsOnMap() {
        if (osmMapView == null) return;

        osmMapView.getOverlays().clear();

        List<Participant> participants = participantRepository.findByTeam("dowolny_id");
        for (Participant p : participants) {
            if (p.getPosition() != null) {
                Marker marker = new Marker(osmMapView);
                marker.setPosition(new GeoPoint(p.getPosition().getLatitude(), p.getPosition().getLongitude()));

                // Wyraźne oznaczenie lidera / urządzenia głównego
                if (p.getRole() == Role.DOWODCA) {
                    marker.setTitle("👑 " + p.getName() + " [LIDER / URZĄDZENIE GŁÓWNE]");
                } else {
                    marker.setTitle(p.getName());
                }

                marker.setSnippet("Rola: " + p.getRole() + " | Bateria: " + p.getBatteryLevel() + "%");
                marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
                osmMapView.getOverlays().add(marker);
            }
        }
        for (GroupAttentionPoint ap : attentionPoints) addAttentionPoint(ap);
        osmMapView.getOverlays().add(0, new MapEventsOverlay(new MapEventsReceiver() { public boolean singleTapConfirmedHelper(GeoPoint g) { return false; } public boolean longPressHelper(GeoPoint g) { showAddPointDialog(g); return true; } }));
        osmMapView.invalidate();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (osmMapView != null) osmMapView.onResume();
        themeController.onResume();
        locationService.startTracking();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (osmMapView != null) osmMapView.onPause();
        locationService.stopTracking();
        themeController.onPause();
    }
    @Override
    protected void onDestroy() {
        voicePlayer.stop();
        themeController.close();
        super.onDestroy();
    }

    private void addAttentionPoint(GroupAttentionPoint ap) {
        if (osmMapView == null || ap == null || ap.point == null || ap.point.getPosition() == null) return;
        GeoPosition pos = ap.point.getPosition();
        Marker m = new Marker(osmMapView);
        m.setPosition(new GeoPoint(pos.getLatitude(), pos.getLongitude()));
        m.setTitle(ap.point.getLabel());
        m.setOnMarkerClickListener((marker, mapView) -> {
            String msg = "[" + ap.label + "]" + (ap.notes.isEmpty() ? "" : "\n" + ap.notes);
            new AlertDialog.Builder(this).setTitle(ap.point.getLabel()).setMessage(msg)
                .setPositiveButton("Wyznacz trase", (d, w) -> NavigationIntents.openRoute(this, pos, ap.point.getLabel()))
                .setNegativeButton("Zamknij", null).show();
            return true;
        });
        osmMapView.getOverlays().add(m);
        m.showInfoWindow();
        osmMapView.invalidate();
    }

    private void showAddPointDialog(GeoPoint g) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        EditText etT = new EditText(this); etT.setHint("Tytuł punktu"); box.addView(etT);
        EditText etL = new EditText(this); etL.setHint("Kategoria (np. wydarzenie, zbiórka)"); box.addView(etL);
        EditText etN = new EditText(this); etN.setHint("Informacje dla grupy"); box.addView(etN);
        new AlertDialog.Builder(this).setTitle("Nowy punkt uwagi").setView(box)
            .setPositiveButton("Dodaj", (d, w) -> {
                String t = etT.getText().toString().trim();
                if (t.isEmpty()) t = "Punkt uwagi";
                long now = System.currentTimeMillis();
                FixedPoint fp = new FixedPoint("pt-" + now, new GeoPosition(g.getLatitude(), g.getLongitude(), now), FixedPointType.INNE, t);
                GroupAttentionPoint ap = new GroupAttentionPoint("pt-" + now, fp, etL.getText().toString(), etN.getText().toString(), new LocalProfileStore(this).getOrCreateId(), now);
                attentionPoints.add(ap); savePointsLocal();
                addAttentionPoint(ap); if (com.szukajmysie.data.TeamSession.transport != null) com.szukajmysie.data.TeamSession.transport.publishPoint(ap);
            }).setNegativeButton("Anuluj", null).show();
    }

    private void savePointsLocal() {
        try {
            org.json.JSONArray a = new org.json.JSONArray();
            for (GroupAttentionPoint ap : attentionPoints) a.put(ap.toJson());
            getSharedPreferences("optifind_points", MODE_PRIVATE).edit().putString("list", a.toString()).apply();
        } catch (Exception ignored) {}
    }
    private void loadPointsLocal() {
        try {
            String raw = getSharedPreferences("optifind_points", MODE_PRIVATE).getString("list", "[]");
            org.json.JSONArray a = new org.json.JSONArray(raw);
            attentionPoints.clear();
            for (int i = 0; i < a.length(); i++) {
                GroupAttentionPoint ap = GroupAttentionPoint.fromJson(a.getString(i));
                attentionPoints.add(ap);
                addAttentionPoint(ap);
            }
        } catch (Exception ignored) {}
    }
}