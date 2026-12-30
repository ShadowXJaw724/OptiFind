package com.szukajmysie.data;

import com.szukajmysie.model.Participant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InMemoryParticipantRepository implements ParticipantRepository {

    private final Map<String, Participant> participants = new HashMap<>();

    @Override
    public void save(Participant participant) {
        if (participant == null || participant.getId() == null) return;
        participants.put(participant.getId(), participant);
    }

    @Override
    public Participant findById(String id) {
        return participants.get(id);
    }

    @Override
    public List<Participant> findByTeam(String teamId) {
        List<Participant> result = new ArrayList<>();
        if (teamId == null) return result;
        for (Participant p : participants.values()) {
            if (teamId.equals(p.getTeamId())) {
                result.add(p);
            }
        }
        return result;
    }

    @Override
    public void delete(String id) {
        participants.remove(id);
    }

    /** @return wszyscy uczestnicy (kopia) */
    public List<Participant> findAll() {
        return new ArrayList<>(participants.values());
    }
}