package com.szukajmysie.service;

import com.szukajmysie.data.InMemoryParticipantRepository;
import com.szukajmysie.data.ParticipantRepository;
import com.szukajmysie.model.Participant;
import com.szukajmysie.model.Role;
import com.szukajmysie.model.Team;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * Zarządza cyklem życia zespołu: tworzeniem, wdrażaniem nowych uczestników
 * oraz hierarchią ról (dowódca / zastępca / uczestnik).
 */
public class TeamManager {

    private final ParticipantRepository participantRepository;
    private final Map<String, Team> teams = new HashMap<>();

    /**
     * Konstruktor bezargumentowy (kompatybilność z istniejącym UI).
     * Tworzy własne repozytorium w pamięci.
     */
    public TeamManager() {
        this(new InMemoryParticipantRepository());
    }

    public TeamManager(ParticipantRepository participantRepository) {
        this.participantRepository = participantRepository;
    }

    /**
     * Tworzy nowy zespół i ustawia podanego uczestnika jako dowódcę.
     */
    public Team createTeam(String name, Participant leader) {
        if (name == null || leader == null) {
            throw new IllegalArgumentException("name i leader nie mogą być null");
        }
        String teamId = UUID.randomUUID().toString();
        Team team = new Team(teamId, name);

        leader.setRole(Role.DOWODCA);
        leader.setTeamId(teamId);
        team.getParticipants().add(leader);
        participantRepository.save(leader);

        teams.put(teamId, team);
        return team;
    }

    public void joinTeam(String teamId, Participant participant) {
        if (teamId == null || participant == null) {
            throw new IllegalArgumentException("teamId i participant nie mogą być null");
        }
        Team team = teams.get(teamId);
        if (team == null) {
            throw new IllegalStateException("Nie ma zespołu o id=" + teamId);
        }
        if (participant.getTeamId() != null && !participant.getTeamId().equals(teamId)) {
            throw new IllegalStateException("Uczestnik " + participant.getId()
                    + " należy już do innego zespołu: " + participant.getTeamId());
        }
        participant.setTeamId(teamId);
        if (!team.getParticipants().contains(participant)) {
            team.getParticipants().add(participant);
        }
        participantRepository.save(participant);
    }

    public void promoteToDeputy(String participantId) {
        Participant p = requireParticipant(participantId);
        if (p.getRole() == Role.DOWODCA) {
            throw new IllegalStateException("Dowódca nie może być zastępcą samego siebie");
        }
        p.setRole(Role.ZASTEPCA);
        participantRepository.save(p);
    }

    public void transferCommand(String fromId, String toId) {
        if (fromId == null || toId == null || fromId.equals(toId)) {
            throw new IllegalArgumentException("fromId i toId muszą być różne i nie-null");
        }
        Participant from = requireParticipant(fromId);
        Participant to = requireParticipant(toId);

        if (from.getRole() != Role.DOWODCA) {
            throw new IllegalStateException("Uczestnik " + fromId + " nie jest dowódcą");
        }
        if (!Objects.equals(from.getTeamId(), to.getTeamId())) {
            throw new IllegalStateException("Uczestnicy muszą być w tym samym zespole");
        }

        from.setRole(Role.UCZESTNIK);
        to.setRole(Role.DOWODCA);
        participantRepository.save(from);
        participantRepository.save(to);
    }

    public void changeRole(String participantId, Role role) {
        if (role == null) throw new IllegalArgumentException("role nie może być null");
        Participant p = requireParticipant(participantId);
        p.setRole(role);
        participantRepository.save(p);
    }

    public Team getTeam(String teamId) {
        return teams.get(teamId);
    }

    private Participant requireParticipant(String id) {
        Participant p = participantRepository.findById(id);
        if (p == null) {
            throw new IllegalStateException("Nie ma uczestnika o id=" + id);
        }
        return p;
    }
}