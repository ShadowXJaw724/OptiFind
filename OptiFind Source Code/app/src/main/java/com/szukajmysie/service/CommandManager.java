package com.szukajmysie.service;

import com.szukajmysie.model.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class CommandManager {
    private final Team team;
    private final List<Command> commandHistory;

    public CommandManager(Team team) {
        this.team = team;
        this.commandHistory = new ArrayList<>();
    }

    public Command issueAssembly(String leaderId, GeoPosition meetingPoint) {
        Command cmd = createCommand(leaderId, CommandType.ZBIORKA);
        cmd.setTargetPoint(meetingPoint);
        cmd.setText("Zbiorka w wyznaczonym punkcie");
        return cmd;
    }

    public Command issueMove(String leaderId, String text) {
        Command cmd = createCommand(leaderId, CommandType.RUSZAJCIE);
        cmd.setText(text);
        return cmd;
    }

    public Command issueStop(String leaderId, String reason) {
        Command cmd = createCommand(leaderId, CommandType.STOP);
        cmd.setText(reason);
        return cmd;
    }

    public Command issueAlert(String leaderId, String warning) {
        Command cmd = createCommand(leaderId, CommandType.UWAGA);
        cmd.setText(warning);
        return cmd;
    }

    public void assignToAll(Command cmd) {
        cmd.getToIds().clear();
        commandHistory.add(cmd);
    }

    public void assignToSelected(Command cmd, List<String> participantIds) {
        cmd.getToIds().clear();
        cmd.getToIds().addAll(participantIds);
        commandHistory.add(cmd);
    }

    public void assignToSingle(Command cmd, String participantId) {
        cmd.getToIds().clear();
        cmd.getToIds().add(participantId);
        commandHistory.add(cmd);
    }

    private Command createCommand(String leaderId, CommandType type) {
        String cmdId = UUID.randomUUID().toString();
        Command cmd = new Command(cmdId, leaderId, type);
        cmd.setTimestamp(System.currentTimeMillis());
        return cmd;
    }

    public List<Command> getCommandHistory() {
        return new ArrayList<>(commandHistory);
    }

    public List<Command> getCommandsForParticipant(String participantId) {
        return commandHistory.stream()
            .filter(cmd -> cmd.getToIds().isEmpty() || cmd.getToIds().contains(participantId))
            .collect(Collectors.toList());
    }
}