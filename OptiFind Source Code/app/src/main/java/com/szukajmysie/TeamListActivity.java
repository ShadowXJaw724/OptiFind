package com.szukajmysie;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.szukajmysie.data.ParticipantRepository;
import com.szukajmysie.data.SharedPreferencesParticipantRepository;
import com.szukajmysie.model.GeoPosition;
import com.szukajmysie.model.Participant;
import com.szukajmysie.model.Resource;
import com.szukajmysie.model.ResourceType;
import com.szukajmysie.model.Role;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class TeamListActivity extends AppCompatActivity {

    private static final String TEAM_ID = "team_alpha";

    private ParticipantRepository repository;
    private ListView listView;
    private List<Participant> participantsList;
    private TextView tvTeamTitle;
    private AdaptiveThemeController themeController;
    private String currentTeamName = "Zespół Ratunkowy Alpha";

    private static final String[] PRESET_SKILLS = {
            "Pierwsza pomoc", "Nawigacja GPS", "Obsługa mapy", "Ratownictwo", "Łączność radiowa"
    };

    private static final String[] PRESET_RESOURCES = {
            "Apteczka / Nosze (MEDYCZNY)",
            "Piła / Lina ratownicza (NARZEDZIE)",
            "Namiot / Śpiwór (SCHRONIENIE)",
            "Quad / Pojazd terenowy (TRANSPORT)",
            "Radiotelefon / Powerbank (INNE)"
    };
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_team_list);
        setTitle("Zarządzanie Zespołem");

        tvTeamTitle = findViewById(R.id.tvTeamTitle);
        listView = findViewById(R.id.lvParticipants);
        Button btnAddParticipant = findViewById(R.id.btnAddParticipant);
        Button btnModifyTeam = findViewById(R.id.btnModifyTeam);

        themeController = new AdaptiveThemeController(this, findViewById(R.id.teamRoot));
        themeController.setOnPaletteApplied(this::restyleVisibleParticipants);

        repository = new SharedPreferencesParticipantRepository(this);
        seedDefaultsIfEmpty();
        refreshList();

        btnAddParticipant.setOnClickListener(v -> showParticipantEditorDialog(null));
        if (btnModifyTeam != null) btnModifyTeam.setOnClickListener(v -> showModifyTeamDialog());
        listView.setOnItemClickListener((parent, view, position, id) -> showParticipantEditorDialog(participantsList.get(position)));
    }

    private void seedDefaultsIfEmpty() {
        if (!repository.findByTeam("dowolny_id").isEmpty()) return;

        Participant p1 = new Participant("1", "Jan Kowalski");
        p1.setTeamId(TEAM_ID);
        p1.setRole(Role.DOWODCA);
        p1.setBatteryLevel(92);
        p1.setPosition(new GeoPosition(52.2297, 21.0122, System.currentTimeMillis()));
        p1.getSkills().add("Nawigacja GPS");
        p1.getSkills().add("Obsługa mapy");
        p1.getResources().add(new Resource("Radiotelefon", ResourceType.INNE));

        Participant p2 = new Participant("2", "Anna Nowak");
        p2.setTeamId(TEAM_ID);
        p2.setRole(Role.ZASTEPCA);
        p2.setBatteryLevel(85);
        p2.setPosition(new GeoPosition(52.2317, 21.0152, System.currentTimeMillis()));
        p2.getSkills().add("Pierwsza pomoc");
        p2.getSkills().add("Ratownictwo");
        p2.getResources().add(new Resource("Apteczka / Nosze", ResourceType.MEDYCZNY));

        repository.save(p1);
        repository.save(p2);
    }

    private void showParticipantEditorDialog(@Nullable Participant existing) {
        boolean isEdit = existing != null;
        ScrollView scroll = new ScrollView(this);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 32, 48, 24);
        scroll.addView(layout);

        EditText etName = new EditText(this);
        etName.setHint("Imię i nazwisko uczestnika");
        if (isEdit) etName.setText(existing.getName());
        layout.addView(etName);

        TextView lblRole = new TextView(this);
        lblRole.setText("\nRola w zespole:");
        layout.addView(lblRole);

        Spinner spRole = new Spinner(this);
        Role[] roles = Role.values();
        String[] roleNames = new String[roles.length];
        for (int i = 0; i < roles.length; i++) roleNames[i] = roles[i].name();
        ArrayAdapter<String> roleAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, roleNames);
        roleAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spRole.setAdapter(roleAdapter);
        if (isEdit && existing.getRole() != null) spRole.setSelection(existing.getRole().ordinal());
        layout.addView(spRole);

        TextView lblSkills = new TextView(this);
        lblSkills.setText("\nUmiejętności (Skills):");
        layout.addView(lblSkills);

        List<CheckBox> skillBoxes = new ArrayList<>();
        for (String s : PRESET_SKILLS) {
            CheckBox cb = new CheckBox(this);
            cb.setText(s);
            if (isEdit && existing.getSkills().contains(s)) cb.setChecked(true);
            layout.addView(cb);
            skillBoxes.add(cb);
        }

        EditText etCustomSkill = new EditText(this);
        etCustomSkill.setHint("Inne umiejętności (oddziel przecinkiem)");
        if (isEdit) {
            List<String> extraSkills = new ArrayList<>();
            for (String s : existing.getSkills()) {
                boolean preset = false;
                for (String p : PRESET_SKILLS) if (p.equals(s)) preset = true;
                if (!preset) extraSkills.add(s);
            }
            if (!extraSkills.isEmpty()) etCustomSkill.setText(TextUtils.join(", ", extraSkills));
        }
        layout.addView(etCustomSkill);
        TextView lblRes = new TextView(this);
        lblRes.setText("\nZasoby / Wyposażenie (Resources):");
        layout.addView(lblRes);

        List<CheckBox> resBoxes = new ArrayList<>();
        for (String rLabel : PRESET_RESOURCES) {
            CheckBox cb = new CheckBox(this);
            cb.setText(rLabel);
            String cleanName = rLabel.substring(0, rLabel.indexOf(" ("));
            if (isEdit) {
                for (Resource er : existing.getResources()) {
                    if (er.getName().equalsIgnoreCase(cleanName)) cb.setChecked(true);
                }
            }
            layout.addView(cb);
            resBoxes.add(cb);
        }

        EditText etCustomRes = new EditText(this);
        etCustomRes.setHint("Własny zasób (np. Kamera termowizyjna)");
        layout.addView(etCustomRes);

        Spinner spCustomResType = new Spinner(this);
        ResourceType[] rTypes = ResourceType.values();
        String[] rTypeNames = new String[rTypes.length];
        for (int i = 0; i < rTypes.length; i++) rTypeNames[i] = "Kategoria: " + rTypes[i].name();
        ArrayAdapter<String> rtAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, rTypeNames);
        rtAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCustomResType.setAdapter(rtAdapter);
        layout.addView(spCustomResType);

        AlertDialog.Builder builder = new AlertDialog.Builder(this)
                .setTitle(isEdit ? "Edytuj uczestnika" : "Nowy uczestnik zespołu")
                .setView(scroll)
                .setPositiveButton("Zapisz", (d, w) -> {
                    String name = etName.getText().toString().trim();
                    if (name.isEmpty()) {
                        Toast.makeText(this, "Podaj imię i nazwisko!", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    Participant target = new Participant(isEdit ? existing.getId() : UUID.randomUUID().toString(), name);
                    target.setTeamId(TEAM_ID);
                    target.setBatteryLevel(isEdit ? existing.getBatteryLevel() : 100);
                    target.setConnectionState(isEdit ? existing.getConnectionState() : null);
                    target.setPosition(isEdit && existing.getPosition() != null ? existing.getPosition()
                            : new GeoPosition(52.2297 + (Math.random() - 0.5) * 0.006, 21.0122 + (Math.random() - 0.5) * 0.006, System.currentTimeMillis()));
                    target.setRole(roles[spRole.getSelectedItemPosition()]);

                    for (CheckBox cb : skillBoxes) if (cb.isChecked()) target.getSkills().add(cb.getText().toString());
                    String customSkillsRaw = etCustomSkill.getText().toString().trim();
                    if (!customSkillsRaw.isEmpty()) {
                        for (String part : customSkillsRaw.split(",")) {
                            if (!part.trim().isEmpty()) target.getSkills().add(part.trim());
                        }
                    }

                    ResourceType[] presetTypes = {ResourceType.MEDYCZNY, ResourceType.NARZEDZIE, ResourceType.SCHRONIENIE, ResourceType.TRANSPORT, ResourceType.INNE};
                    for (int i = 0; i < resBoxes.size(); i++) {
                        if (resBoxes.get(i).isChecked()) {
                            String full = resBoxes.get(i).getText().toString();
                            target.getResources().add(new Resource(full.substring(0, full.indexOf(" (")), presetTypes[i]));
                        }
                    }
                    String customRes = etCustomRes.getText().toString().trim();
                    if (!customRes.isEmpty()) {
                        target.getResources().add(new Resource(customRes, rTypes[spCustomResType.getSelectedItemPosition()]));
                    }

                    repository.save(target);
                    refreshList();
                    Toast.makeText(this, "Zapisano: " + target.getName(), Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Anuluj", null);

        if (isEdit) {
            builder.setNeutralButton("Usuń", (d, w) -> {
                repository.delete(existing.getId());
                refreshList();
            });
        }
        builder.show();
    }

    private void showModifyTeamDialog() {
        EditText et = new EditText(this);
        et.setText(currentTeamName);
        new AlertDialog.Builder(this).setTitle("Nazwa zespołu").setView(et)
                .setPositiveButton("Zapisz", (d, w) -> { if (!et.getText().toString().trim().isEmpty()) { currentTeamName = et.getText().toString().trim(); refreshList(); } })
                .setNegativeButton("Anuluj", null).show();
    }

    private void refreshList() {
        participantsList = repository.findByTeam("dowolny_id");
        if (tvTeamTitle != null) tvTeamTitle.setText(currentTeamName + " (" + participantsList.size() + " os.):");
        ArrayAdapter<Participant> adapter = new ArrayAdapter<Participant>(this, R.layout.item_participant, participantsList) {
            @NonNull
            @Override
            public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                if (convertView == null) convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_participant, parent, false);
                Participant p = getItem(position);
                TextView tvName = convertView.findViewById(R.id.tvParticipantName);
                TextView tvDetails = convertView.findViewById(R.id.tvParticipantDetails);
                if (p != null) {
                    if (tvName != null) tvName.setText(p.getName() + " [" + p.getRole() + "]");
                    String skillsStr = p.getSkills().isEmpty() ? "brak" : TextUtils.join(", ", p.getSkills());
                    List<String> resLabels = new ArrayList<>();
                    for (Resource r : p.getResources()) resLabels.add(r.getName() + " (" + r.getType() + ")");
                    String resStr = resLabels.isEmpty() ? "brak" : TextUtils.join(", ", resLabels);
                    if (tvDetails != null) tvDetails.setText("Umiejętności: " + skillsStr + "\nZasoby: " + resStr + "\nBateria: " + p.getBatteryLevel() + "%");
                }
                themeController.styleParticipantRow(convertView);
                return convertView;
            }
        };
        listView.setAdapter(adapter);
    }

    private void restyleVisibleParticipants() {
        if (listView == null) return;
        for (int i = 0; i < listView.getChildCount(); i++) themeController.styleParticipantRow(listView.getChildAt(i));
    }

    @Override protected void onResume() { super.onResume(); themeController.onResume(); refreshList(); }
    @Override protected void onPause() { themeController.onPause(); super.onPause(); }
    @Override protected void onDestroy() { themeController.close(); super.onDestroy(); }
}