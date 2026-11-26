package com.szukajmysie.service;

import com.szukajmysie.data.ParticipantRepository;
import com.szukajmysie.model.Command;
import com.szukajmysie.model.CommandResponse;
import com.szukajmysie.model.FixedPoint;
import com.szukajmysie.model.FixedPointType;
import com.szukajmysie.model.GeoPosition;
import com.szukajmysie.model.Participant;
import com.szukajmysie.model.Role;
import com.szukajmysie.model.Team;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Obsługuje polecenia dowódcy i odpowiedzi uczestników.
 * Wysyłanie poleceń oraz ustawianie punktu spotkania wymaga roli
 * dowódcy lub zastępcy.
 */
public class CommandService {

    private final ParticipantRepository participantRepository;
    private final TeamManager teamManager;

    private final List<Command> sentCommands = new ArrayList<>();
    private final Map<String, List<CommandResponse>> responsesByCommandId = new HashMap<>();

    public CommandService(ParticipantRepository participantRepository, TeamManager teamManager) {
        this.participantRepository = participantRepository;
        this.teamManager = teamManager;
    }

    /**
     * Wysyła polecenie do wybranych uczestników lub całego zespołu.
     *
     * @param command polecenie do wysłania
     * @throws SecurityException gdy nadawca nie ma uprawnień dowódcy/zastępcy
     */
    public void sendCommand(Command command) {
        if (command == null || command.getFromId() == null) {
            throw new IllegalArgumentException("command i fromId nie mogą być null");
        }
        Participant sender = participantRepository.findById(command.getFromId());
        if (sender == null) {
            throw new IllegalStateException("Nie ma uczestnika o id=" + command.getFromId());
        }
        if (sender.getRole() != Role.DOWODCA && sender.getRole() != Role.ZASTEPCA) {
            throw new SecurityException("Wysyłanie poleceń wymaga roli DOWODCA lub ZASTEPCA");
        }
        command.setTimestamp(System.currentTimeMillis());
        sentCommands.add(command);
    }

    /**
     * Rejestruje odpowiedź uczestnika na polecenie.
     *
     * @param response odpowiedź uczestnika
     */
    public void respondToCommand(CommandResponse response) {
        if (response == null || response.getCommandId() == null || response.getParticipantId() == null) {
            throw new IllegalArgumentException("response, commandId i participantId nie mogą być null");
        }
        response.setTimestamp(System.currentTimeMillis());
        responsesByCommandId
                .computeIfAbsent(response.getCommandId(), k -> new ArrayList<>())
                .add(response);
    }

    /**
     * Ustawia wspólny punkt spotkania widoczny dla całego zespołu.
     *
     * @param fromId   identyfikator osoby wywołującej (musi być dowódcą lub zastępcą)
     * @param position położenie punktu spotkania
     * @throws SecurityException gdy wywołujący nie ma uprawnień
     */
    public void setMeetingPoint(String fromId, GeoPosition position) {
        if (fromId == null || position == null) {
            throw new IllegalArgumentException("fromId i position nie mogą być null");
        }
        Participant sender = participantRepository.findById(fromId);
        if (sender == null) {
            throw new IllegalStateException("Nie ma uczestnika o id=" + fromId);
        }
        if (sender.getRole() != Role.DOWODCA && sender.getRole() != Role.ZASTEPCA) {
            throw new SecurityException("Ustawianie punktu spotkania wymaga roli DOWODCA lub ZASTEPCA");
        }
        String teamId = sender.getTeamId();
        if (teamId == null) {
            throw new IllegalStateException("Uczestnik " + fromId + " nie należy do żadnego zespołu");
        }
        Team team = teamManager.getTeam(teamId);
        if (team == null) {
            throw new IllegalStateException("Nie ma zespołu o id=" + teamId);
        }
        FixedPoint point = new FixedPoint(
                UUID.randomUUID().toString(),
                position,
                FixedPointType.PUNKT_SPOTKANIA,
                "Punkt spotkania");
        team.getFixedPoints().add(point);
    }

    /** @return lista wysłanych poleceń (kopia, do odczytu) */
    public List<Command> getSentCommands() {
        return new ArrayList<>(sentCommands);
    }

    /** @return odpowiedzi na dane polecenie (kopia; pusta lista gdy brak) */
    public List<CommandResponse> getResponsesFor(String commandId) {
        List<CommandResponse> list = responsesByCommandId.get(commandId);
        return list == null ? new ArrayList<>() : new ArrayList<>(list);
    }
}