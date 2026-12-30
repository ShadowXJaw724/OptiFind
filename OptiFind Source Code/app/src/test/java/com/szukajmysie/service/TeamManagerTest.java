package com.szukajmysie.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;

import com.szukajmysie.data.InMemoryParticipantRepository;
import com.szukajmysie.data.ParticipantRepository;
import com.szukajmysie.model.Participant;
import com.szukajmysie.model.Role;
import com.szukajmysie.model.Team;

import org.junit.Before;
import org.junit.Test;

public class TeamManagerTest {

    private ParticipantRepository repo;
    private TeamManager manager;

    @Before
    public void setUp() {
        repo = new InMemoryParticipantRepository();
        manager = new TeamManager(repo);
    }

    @Test
    public void createTeam_setsLeaderAsDowodca() {
        Participant leader = new Participant("l1", "Leader");
        repo.save(leader);

        Team team = manager.createTeam("Alpha", leader);

        assertNotNull(team.getId());
        assertEquals(Role.DOWODCA, leader.getRole());
        assertEquals(team.getId(), leader.getTeamId());
        assertEquals(1, team.getParticipants().size());
    }

    @Test
    public void createTeam_nullLeader_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> manager.createTeam("Alpha", null));
    }

    @Test
    public void joinTeam_addsParticipant() {
        Participant leader = new Participant("l1", "Leader");
        repo.save(leader);
        Team team = manager.createTeam("Alpha", leader);

        Participant p = new Participant("p1", "Piotr");
        repo.save(p);
        manager.joinTeam(team.getId(), p);

        assertEquals(team.getId(), p.getTeamId());
        assertEquals(2, team.getParticipants().size());
    }

    @Test
    public void joinTeam_unknownTeam_throws() {
        Participant p = new Participant("p1", "Piotr");
        repo.save(p);

        assertThrows(IllegalStateException.class,
                () -> manager.joinTeam("nie-ma", p));
    }

    @Test
    public void joinTeam_differentTeam_throws() {
        Participant l1 = new Participant("l1", "L1");
        repo.save(l1);
        Team t1 = manager.createTeam("A", l1);

        Participant l2 = new Participant("l2", "L2");
        repo.save(l2);
        Team t2 = manager.createTeam("B", l2);

        Participant p = new Participant("p1", "P");
        repo.save(p);
        manager.joinTeam(t1.getId(), p);

        assertThrows(IllegalStateException.class,
                () -> manager.joinTeam(t2.getId(), p));
    }

    @Test
    public void promoteToDeputy_changesRole() {
        Participant leader = new Participant("l1", "L1");
        repo.save(leader);
        Team team = manager.createTeam("A", leader);

        Participant p = new Participant("p1", "P");
        repo.save(p);
        manager.joinTeam(team.getId(), p);

        manager.promoteToDeputy("p1");
        assertEquals(Role.ZASTEPCA, p.getRole());
    }

    @Test
    public void promoteToDeputy_onLeader_throws() {
        Participant leader = new Participant("l1", "L1");
        repo.save(leader);
        manager.createTeam("A", leader);

        assertThrows(IllegalStateException.class,
                () -> manager.promoteToDeputy("l1"));
    }

    @Test
    public void transferCommand_swapsRoles() {
        Participant leader = new Participant("l1", "L1");
        repo.save(leader);
        Team team = manager.createTeam("A", leader);

        Participant p = new Participant("p1", "P");
        repo.save(p);
        manager.joinTeam(team.getId(), p);

        manager.transferCommand("l1", "p1");

        assertEquals(Role.UCZESTNIK, leader.getRole());
        assertEquals(Role.DOWODCA, p.getRole());
    }

    @Test
    public void transferCommand_nonLeader_throws() {
        Participant leader = new Participant("l1", "L1");
        repo.save(leader);
        Team team = manager.createTeam("A", leader);

        Participant p = new Participant("p1", "P");
        repo.save(p);
        manager.joinTeam(team.getId(), p);

        assertThrows(IllegalStateException.class,
                () -> manager.transferCommand("p1", "l1"));
    }

    @Test
    public void transferCommand_differentTeams_throws() {
        Participant l1 = new Participant("l1", "L1");
        repo.save(l1);
        manager.createTeam("A", l1);

        Participant l2 = new Participant("l2", "L2");
        repo.save(l2);
        manager.createTeam("B", l2);

        assertThrows(IllegalStateException.class,
                () -> manager.transferCommand("l1", "l2"));
    }

    @Test
    public void changeRole_works() {
        Participant p = new Participant("p1", "P");
        repo.save(p);

        manager.changeRole("p1", Role.ZASTEPCA);
        assertEquals(Role.ZASTEPCA, p.getRole());
    }
}