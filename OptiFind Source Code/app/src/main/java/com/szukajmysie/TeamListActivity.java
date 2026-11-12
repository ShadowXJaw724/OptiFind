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

        ParticipantRepository repository = new InMemoryParticipantRepository();

        repository.save(new Participant("1", "Jan Kowalski (Lider)"));
        repository.save(new Participant("2", "Anna Nowak"));
        repository.save(new Participant("3", "Piotr Wiśniewski"));

        List<Participant> participants = repository.findByTeam("dowolny_id");

        List<String> displayList = new ArrayList<>();
        for (Participant p : participants) {
            displayList.add(p.getName() + " - " + p.getRole().name());
        }

        ListView listView = findViewById(R.id.lvParticipants);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                displayList
        );
        listView.setAdapter(adapter);
    }
}