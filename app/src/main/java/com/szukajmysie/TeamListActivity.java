package com.szukajmysie;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import com.szukajmysie.data.InMemoryParticipantRepository;
import com.szukajmysie.data.ParticipantRepository;
import com.szukajmysie.model.Participant;

import java.util.ArrayList;
import java.util.List;

public class TeamListActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_team_list);

        setTitle("Lista Uczestników");

        // 1. Tworzymy repozytorium (na razie nowe, żeby mieć dane do testów)
        ParticipantRepository repository = new InMemoryParticipantRepository();

        // 2. Dodajemy uczestników (zamiast prawdziwej bazy)
        repository.save(new Participant("1", "Jan Kowalski (Lider)"));
        repository.save(new Participant("2", "Anna Nowak"));
        repository.save(new Participant("3", "Piotr Wiśniewski"));

        // 3. Pobieramy listę
        List<Participant> participants = repository.findByTeam("dowolny_id");

        // 4. Zamieniamy na listę tekstów
        List<String> displayList = new ArrayList<>();
        for (Participant p : participants) {
            displayList.add(p.getName() + " - " + p.getRole().name());
        }

        // 5. Podłączamy do ListView
        ListView listView = findViewById(R.id.lvParticipants);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                displayList
        );
        listView.setAdapter(adapter);
    }
}