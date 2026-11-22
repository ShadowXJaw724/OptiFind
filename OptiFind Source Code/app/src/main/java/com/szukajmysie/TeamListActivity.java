package com.szukajmysie;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.szukajmysie.data.InMemoryParticipantRepository;
import com.szukajmysie.data.ParticipantRepository;
import com.szukajmysie.model.GeoPosition;
import com.szukajmysie.model.Participant;
import com.szukajmysie.model.Role;

import java.util.List;

/**
 * Aktywność zarządzania zespołem z wyraźnym kontrastem tekstu oraz dodawaniem/usuwaniem członków.
 */
public class TeamListActivity extends AppCompatActivity {

    private ParticipantRepository repository;
    private ListView listView;
    private List<Participant> participantsList;
    private TextView tvTeamTitle;
    private AdaptiveThemeController themeController;

    private String currentTeamName = "Zespół Ratunkowy Alpha";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_team_list);

        setTitle("Zarządzanie Zespołem");

        tvTeamTitle = findViewById(R.id.tvTeamTitle);
        listView = findViewById(R.id.lvParticipants);
        Button btnAddParticipant = findViewById(R.id.btnAddParticipant);
        Button btnModifyTeam = findViewById(R.id.btnModifyTeam);

        // Shared sensor + colors (same class as MainActivity and MapActivity).
        themeController = new AdaptiveThemeController(this, findViewById(R.id.teamRoot));
        themeController.setOnPaletteApplied(this::restyleVisibleParticipants);

        repository = new InMemoryParticipantRepository();


        if (repository.findByTeam("dowolny_id").isEmpty()) {
            Participant p1 = new Participant("1", "Jan Kowalski");
            p1.setRole(Role.DOWODCA);
            p1.setBatteryLevel(90);
            p1.setPosition(new GeoPosition(52.2297, 21.0122, System.currentTimeMillis()));

            Participant p2 = new Participant("2", "Anna Nowak");
            p2.setRole(Role.ZASTEPCA);
            p2.setBatteryLevel(85);
            p2.setPosition(new GeoPosition(52.2317, 21.0152, System.currentTimeMillis()));

            Participant p3 = new Participant("3", "Piotr Wiśniewski");
            p3.setRole(Role.UCZESTNIK);
            p3.setBatteryLevel(75);
            p3.setPosition(new GeoPosition(52.2260, 21.0080, System.currentTimeMillis()));

            Participant p4 = new Participant("4", "Katarzyna Zielińska");
            p4.setRole(Role.UCZESTNIK);
            p4.setBatteryLevel(98);
            p4.setPosition(new GeoPosition(52.2285, 21.0110, System.currentTimeMillis()));

            repository.save(p1);
            repository.save(p2);
            repository.save(p3);
            repository.save(p4);
        }

        refreshList();

        btnAddParticipant.setOnClickListener(v -> showAddParticipantDialog());

        if (btnModifyTeam != null) {
            btnModifyTeam.setOnClickListener(v -> showModifyTeamDialog());
        }

        listView.setOnItemClickListener((parent, view, position, id) -> {
            Participant selected = participantsList.get(position);
            showParticipantOptionsDialog(selected);
        });
    }

    private void refreshList() {
        participantsList = repository.findByTeam("dowolny_id");
        ParticipantAdapter adapter = new ParticipantAdapter(participantsList);
        listView.setAdapter(adapter);
        if (tvTeamTitle != null) {
            tvTeamTitle.setText("Członkowie zespołu (" + participantsList.size() + "):");
        }
    }

    private class ParticipantAdapter extends ArrayAdapter<Participant> {
        public ParticipantAdapter(List<Participant> participants) {
            super(TeamListActivity.this, R.layout.item_participant, participants);
        }

        @NonNull
        @Override
        public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_participant, parent, false);
            }

            Participant p = getItem(position);
            TextView tvName = convertView.findViewById(R.id.tvParticipantName);
            TextView tvDetails = convertView.findViewById(R.id.tvParticipantDetails);

            if (p != null) {
                tvName.setText(p.getName());
                String roleInfo = "Rola: " + p.getRole() + " | Bateria: " + p.getBatteryLevel() + "%";
                if (p.getRole() == Role.DOWODCA) {
                    roleInfo += " ⭐ [LIDER / URZĄDZENIE GŁÓWNE]";
                }
                tvDetails.setText(roleInfo);
            }

            // ListView creates/recycles cells after the Activity's initial scan.
            themeController.styleParticipantRow(convertView);
            return convertView;
        }
    }

    private void restyleVisibleParticipants() {
        if (listView == null) return;
        for (int i = 0; i < listView.getChildCount(); i++) {
            themeController.styleParticipantRow(listView.getChildAt(i));
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        themeController.onResume();
        restyleVisibleParticipants();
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

    private void showAddParticipantDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Dodaj nowego uczestnika");

        final EditText input = new EditText(this);
        input.setHint("Imię i nazwisko");
        builder.setView(input);

        builder.setPositiveButton("Dodaj", (dialog, which) -> {
            String name = input.getText().toString().trim();
            if (!name.isEmpty()) {
                String newId = "user_" + System.currentTimeMillis();
                Participant newP = new Participant(newId, name);
                newP.setRole(Role.UCZESTNIK);
                newP.setBatteryLevel(100);
                newP.setPosition(new GeoPosition(52.2290 + (Math.random() * 0.01), 21.0100 + (Math.random() * 0.01), System.currentTimeMillis()));
                repository.save(newP);
                refreshList();
                Toast.makeText(this, "Dodano uczestnika: " + name, Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Nazwa nie może być pusta", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Anuluj", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    private void showModifyTeamDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Modyfikuj ustawienia zespołu");

        final EditText input = new EditText(this);
        input.setText(currentTeamName);
        builder.setView(input);

        builder.setPositiveButton("Zapisz", (dialog, which) -> {
            String newName = input.getText().toString().trim();
            if (!newName.isEmpty()) {
                currentTeamName = newName;
                setTitle("Zespół: " + currentTeamName);
                Toast.makeText(this, "Zaktualizowano nazwę zespołu!", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Anuluj", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    private void showParticipantOptionsDialog(Participant participant) {
        CharSequence[] options = {"Usuń z zespołu", "Zmień rolę na Dowódca", "Zmień rolę na Zastępca", "Anuluj"};
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Zarządzaj: " + participant.getName());
        builder.setItems(options, (dialog, which) -> {
            if (which == 0) {
                repository.delete(participant.getId());
                refreshList();
                Toast.makeText(this, "Usunięto uczestnika", Toast.LENGTH_SHORT).show();
            } else if (which == 1) {
                participant.setRole(Role.DOWODCA);
                refreshList();
                Toast.makeText(this, "Awansowano na Dowódcę", Toast.LENGTH_SHORT).show();
            } else if (which == 2) {
                participant.setRole(Role.ZASTEPCA);
                refreshList();
                Toast.makeText(this, "Awansowano na Zastępcę", Toast.LENGTH_SHORT).show();
            }
        });
        builder.show();
    }
}
