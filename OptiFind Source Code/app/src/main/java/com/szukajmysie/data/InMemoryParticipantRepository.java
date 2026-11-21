package com.szukajmysie.data;

import com.szukajmysie.model.Participant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InMemoryParticipantRepository implements ParticipantRepository {

    private static final Map<String, Participant> participants = new HashMap<>();

    @Override
    public void save(Participant participant) {
        participants.put(participant.getId(), participant);
    }

    @Override
    public Participant findById(String id) {
        return participants.get(id);
    }

    @Override
    public List<Participant> findByTeam(String teamId) {
        return new ArrayList<>(participants.values());
    }

    @Override
    public void delete(String id) {
        participants.remove(id);
    }
}