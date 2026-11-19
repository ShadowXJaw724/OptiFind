package com.szukajmysie;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class TeamListActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_team_list);

        String teamName = getIntent().getStringExtra("team_name");
        if (teamName == null) teamName = "Zespół Ratunkowy";
        setTitle("Uczestnicy: " + teamName);

        // Tymczasowa lista
        List<String> displayList = new ArrayList<>();
        displayList.add("Jan Kowalski - DOWODCA");
        displayList.add("Anna Nowak - UCZESTNIK");
        displayList.add("Piotr Wiśniewski - UCZESTNIK");

        ListView listView = findViewById(R.id.lvParticipants);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                displayList
        );
        listView.setAdapter(adapter);
    }
}