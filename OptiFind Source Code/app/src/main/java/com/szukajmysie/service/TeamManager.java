package com.szukajmysie.service;

import com.szukajmysie.model.Participant;
import com.szukajmysie.model.Role;
import com.szukajmysie.model.Team;

/**
 * Zarządza cyklem życia zespołu: tworzeniem, wdrażaniem nowych uczestników
 * oraz hierarchią ról (dowódca / zastępca / uczestnik).
 */
public class TeamManager {

    /**
     * Tworzy nowy zespół i ustawia podanego uczestnika jako dowódcę.
     *
     * @param name   nazwa zespołu
     * @param leader uczestnik obejmujący rolę dowódcy
     * @return utworzony zespół
     */
    public Team createTeam(String name, Participant leader) {
        if (leader != null) {
            leader.setRole(Role.DOWODCA);
        }
        Team team = new Team("team_" + System.currentTimeMillis(), name);
        if (leader != null) {
            team.getParticipants().add(leader);
        }
        return team;
    }

    /**
     * Dołącza nowego uczestnika do zespołu (onboarding).
     *
     * @param teamId      identyfikator zespołu
     * @param participant nowy uczestnik
     */
    public void joinTeam(String teamId, Participant participant) {
        if (participant != null) {
            participant.setRole(Role.UCZESTNIK);
        }
    }

    /**
     * Mianuje uczestnika zastępcą dowódcy.
     *
     * @param participantId identyfikator uczestnika
     */
    public void promoteToDeputy(String participantId) {
    }

    /**
     * Przekazuje dowodzenie od jednej osoby do drugiej.
     *
     * @param fromId identyfikator dotychczasowego dowódcy
     * @param toId   identyfikator nowego dowódcy
     */
    public void transferCommand(String fromId, String toId) {
    }

    /**
     * Zmienia rolę uczestnika.
     *
     * @param participantId identyfikator uczestnika
     * @param role          nowa rola
     */
    public void changeRole(String participantId, Role role) {
    }
}