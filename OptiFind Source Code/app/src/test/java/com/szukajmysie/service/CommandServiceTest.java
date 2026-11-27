package com.szukajmysie.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.szukajmysie.data.InMemoryParticipantRepository;
import com.szukajmysie.data.ParticipantRepository;
import com.szukajmysie.model.Command;
import com.szukajmysie.model.CommandResponse;
import com.szukajmysie.model.CommandType;
import com.szukajmysie.model.FixedPoint;
import com.szukajmysie.model.FixedPointType;
import com.szukajmysie.model.GeoPosition;
import com.szukajmysie.model.Participant;
import com.szukajmysie.model.ResponseType;
import com.szukajmysie.model.Role;
import com.szukajmysie.model.Team;

import org.junit.Before;
import org.junit.Test;

public class CommandServiceTest {

    private ParticipantRepository repo;
    private TeamManager teamManager;
    private CommandService commandService;

    private Participant leader;
    private Participant deputy;
    private Participant regular;
    private Team team;

    @Before
    public void setUp() {
        repo = new InMemoryParticipantRepository();
        teamManager = new TeamManager(repo);
        commandService = new CommandService(repo, teamManager);

        leader = new Participant("l1", "Leader");
        repo.save(leader);
        team = teamManager.createTeam("Alpha", leader);

        deputy = new Participant("d1", "Deputy");
        repo.save(deputy);
        teamManager.joinTeam(team.getId(), deputy);
        teamManager.promoteToDeputy("d1");

        regular = new Participant("r1", "Regular");
        repo.save(regular);
        teamManager.joinTeam(team.getId(), regular);
    }

    @Test
    public void sendCommand_byLeader_ok() {
        Command cmd = new Command("c1", "l1", CommandType.ZBIORKA);
        cmd.setText("Zbiórka za 10 min");

        commandService.sendCommand(cmd);

        assertEquals(1, commandService.getSentCommands().size());
    }

    @Test
    public void sendCommand_byDeputy_ok() {
        Command cmd = new Command("c1", "d1", CommandType.UWAGA);
        commandService.sendCommand(cmd);
        assertEquals(1, commandService.getSentCommands().size());
    }

    @Test
    public void sendCommand_byRegular_throwsSecurity() {
        Command cmd = new Command("c1", "r1", CommandType.ZBIORKA);
        assertThrows(SecurityException.class, () -> commandService.sendCommand(cmd));
    }

    @Test
    public void sendCommand_unknownSender_throws() {
        Command cmd = new Command("c1", "nie-ma", CommandType.ZBIORKA);
        assertThrows(IllegalStateException.class, () -> commandService.sendCommand(cmd));
    }

    @Test
    public void sendCommand_setsTimestamp() {
        Command cmd = new Command("c1", "l1", CommandType.ZBIORKA);
        long before = System.currentTimeMillis();
        commandService.sendCommand(cmd);
        assertTrue(cmd.getTimestamp() >= before);
    }

    @Test
    public void respondToCommand_savesAndSetsTimestamp() {
        CommandResponse resp = new CommandResponse("c1", "r1", ResponseType.PRZYJALEM);
        long before = System.currentTimeMillis();

        commandService.respondToCommand(resp);

        assertEquals(1, commandService.getResponsesFor("c1").size());
        assertTrue(resp.getTimestamp() >= before);
    }

    @Test
    public void respondToCommand_multipleForSameCommand() {
        commandService.respondToCommand(new CommandResponse("c1", "r1", ResponseType.PRZYJALEM));
        commandService.respondToCommand(new CommandResponse("c1", "d1", ResponseType.W_DRODZE));

        assertEquals(2, commandService.getResponsesFor("c1").size());
    }

    @Test
    public void setMeetingPoint_byLeader_addsFixedPoint() {
        GeoPosition pos = new GeoPosition(52.23, 21.01, System.currentTimeMillis());
        int before = team.getFixedPoints().size();

        commandService.setMeetingPoint("l1", pos);

        assertEquals(before + 1, team.getFixedPoints().size());
        FixedPoint added = team.getFixedPoints().get(team.getFixedPoints().size() - 1);
        assertEquals(FixedPointType.PUNKT_SPOTKANIA, added.getType());
        assertNotNull(added.getId());
    }

    @Test
    public void setMeetingPoint_byRegular_throwsSecurity() {
        GeoPosition pos = new GeoPosition(52.23, 21.01, System.currentTimeMillis());
        assertThrows(SecurityException.class,
                () -> commandService.setMeetingPoint("r1", pos));
    }

    @Test
    public void setMeetingPoint_participantWithoutTeam_throws() {
        Participant lonely = new Participant("x", "Lonely");
        lonely.setRole(Role.DOWODCA);
        repo.save(lonely);

        GeoPosition pos = new GeoPosition(52.23, 21.01, System.currentTimeMillis());
        assertThrows(IllegalStateException.class,
                () -> commandService.setMeetingPoint("x", pos));
    }
}