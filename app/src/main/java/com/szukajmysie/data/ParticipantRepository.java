package com.szukajmysie.data;

import com.szukajmysie.model.Participant;
import java.util.List;

public interface ParticipantRepository {
    void save(Participant participant);
    Participant findById(String id);
    List<Participant> findByTeam(String teamId);
    void delete(String id);
}