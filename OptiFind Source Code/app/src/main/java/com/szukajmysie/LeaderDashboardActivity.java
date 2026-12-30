package com.szukajmysie;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.database.FirebaseDatabase;
import com.szukajmysie.model.*;
import com.szukajmysie.service.CommandManager;
import com.szukajmysie.service.FirebaseCommunicationService;
import com.szukajmysie.service.ParticipantMessageManager;
import java.util.Arrays;
import java.util.List;

public class LeaderDashboardActivity extends AppCompatActivity {

    private ParticipantMessageManager messageManager;
    private CommandManager commandManager;
    private FirebaseCommunicationService firebaseService;
    private TextView tvStatus;
    private TextView tvResponses;
    private String leaderId = "LEADER_001";
    private Team mockTeam;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_leader_dashboard);

        // 1. Ręczna inicjalizacja Firebase (bez pluginu google-services)
        if (FirebaseApp.getApps(this).isEmpty()) {
            FirebaseOptions options = new FirebaseOptions.Builder()
                .setApiKey("AIzaSyCeNny7OnS_6wnyQUT2sLktmYEgLxUR9x8") // <-- WKLEJ TUTAJ SWÓJ KLUCZ (np. AIzaSy...)
                .setDatabaseUrl("https://optifind-scenarios-default-rtdb.europe-west1.firebasedatabase.app") 
                .setProjectId("optifind-scenarios")
                .setApplicationId("1:123456789000:android:abcdef1234567890") 
                .build();
            FirebaseApp.initializeApp(this, options);
        }

        // Włączenie trybu offline, żeby działało bez internetu
        try { FirebaseDatabase.getInstance().setPersistenceEnabled(true); } catch (Exception ignored) {}

        // 2. Inicjalizacja serwisów
        firebaseService = new FirebaseCommunicationService();
        mockTeam = new Team("TEAM_ALPHA", "Alpha Team");
        messageManager = new ParticipantMessageManager(mockTeam);
        commandManager = new CommandManager(mockTeam);

        // 3. Inicjalizacja UI
        tvStatus = findViewById(R.id.tv_status);
        tvResponses = findViewById(R.id.tv_responses);

        // 4. Dodanie przykładowych uczestników z umiejętnościami
        Participant p1 = new Participant("P1", "Jan (Nawigator)");
        p1.getSkills().add("Nawigacja");
        p1.getSkills().add("Obsługa mapy");
        
        Participant p2 = new Participant("P2", "Anna (Medyk)");
        p2.getSkills().add("Pierwsza pomoc");
        p2.getSkills().add("Ratownictwo");
        
        mockTeam.getParticipants().add(p1);
        mockTeam.getParticipants().add(p2);

        // 5. Obsługa przycisków
        findViewById(R.id.btn_manage_map_points).setOnClickListener(v -> startActivity(new android.content.Intent(this, LeaderMapPointActivity.class)));
        findViewById(R.id.btn_assembly).setOnClickListener(v -> {
            GeoPosition point = new GeoPosition(52.2297, 21.0122, System.currentTimeMillis());
            Command cmd = commandManager.issueAssembly(leaderId, point);
            commandManager.assignToAll(cmd);
            firebaseService.sendCommand(cmd, "ALL");
            listenForCommandResponse(cmd.getId());
            updateStatus("Wyslano ZBIORKA do wszystkich przez Firebase.");
        });

        findViewById(R.id.btn_move).setOnClickListener(v -> {
            Command cmd = commandManager.issueMove(leaderId, "Ruszajcie do sektora B!");
            commandManager.assignToAll(cmd);
            firebaseService.sendCommand(cmd, "ALL");
            listenForCommandResponse(cmd.getId());
            updateStatus("Wyslano RUSZAJCIE do wszystkich.");
        });

        findViewById(R.id.btn_stop).setOnClickListener(v -> {
            Command cmd = commandManager.issueStop(leaderId, "Niebezpieczny teren!");
            commandManager.assignToAll(cmd);
            firebaseService.sendCommand(cmd, "ALL");
            listenForCommandResponse(cmd.getId());
            updateStatus("Wyslano STOP do wszystkich.");
        });

        findViewById(R.id.btn_alert).setOnClickListener(v -> {
            Command cmd = commandManager.issueAlert(leaderId, "Uwaga! Zmiana pogody.");
            commandManager.assignToAll(cmd);
            firebaseService.sendCommand(cmd, "ALL");
            listenForCommandResponse(cmd.getId());
            updateStatus("Wyslano UWAGA do wszystkich.");
        });

        findViewById(R.id.btn_task_medic).setOnClickListener(v -> {
            String targetId = findParticipantBySkill(mockTeam, "Pierwsza pomoc");
            if (targetId != null) {
                Command cmd = commandManager.issueAlert(leaderId, "Pilne: pomoc medyczna wymagana!");
                commandManager.assignToSingle(cmd, targetId);
                firebaseService.sendCommand(cmd, targetId);
                listenForCommandResponse(cmd.getId());
                updateStatus("Zadanie wyslane do medyka: " + targetId);
            } else {
                updateStatus("Blad: Brak medyka w zespole!");
            }
        });

        findViewById(R.id.btn_sms_single).setOnClickListener(v -> {
            Message msg = messageManager.sendSmsToSingle(leaderId, "P1", "Potwierdz odbior.");
            updateStatus("Wyslano SMS do P1 (lokalnie).");
        });

        findViewById(R.id.btn_mms_selected).setOnClickListener(v -> {
            List<String> selectedIds = Arrays.asList("P1", "P2");
            messageManager.sendImageViaMms(leaderId, selectedIds, "/storage/map.jpg");
            updateStatus("Wyslano MMS do wybranych (lokalnie).");
        });
    }

    // Nasłuchiwanie odpowiedzi od uczestników na konkretne polecenie
    private void listenForCommandResponse(String commandId) {
        firebaseService.listenForResponse(commandId, new FirebaseCommunicationService.ResponseCallback() {
            @Override
            public void onResponseReceived(String text, String status) {
                runOnUiThread(() -> {
                    String currentLog = tvResponses.getText().toString();
                    String newEntry = "[" + status + "] " + text + "\n";
                    tvResponses.setText(currentLog + newEntry);
                    Toast.makeText(LeaderDashboardActivity.this, "Odpowiedz: " + text, Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    // Metoda pomocnicza do wyszukiwania uczestnika po umiejętności
    private String findParticipantBySkill(Team team, String requiredSkill) {
        for (Participant p : team.getParticipants()) {
            if (p.getSkills().contains(requiredSkill)) {
                return p.getId();
            }
        }
        return null;
    }

    private void updateStatus(String text) {
        tvStatus.setText("Status: " + text);
        Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
    }
}