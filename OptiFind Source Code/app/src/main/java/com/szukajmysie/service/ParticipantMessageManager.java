package com.szukajmysie.service;

import com.szukajmysie.model.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class ParticipantMessageManager {
    private final Team team;
    private final List<Message> messageHistory;

    public ParticipantMessageManager(Team team) {
        this.team = team;
        this.messageHistory = new ArrayList<>();
    }

    public Message sendTextToAll(String senderId, String text) {
        List<String> allIds = team.getParticipants().stream()
            .map(Participant::getId)
            .collect(Collectors.toList());
        return createMessage(senderId, allIds, RecipientScope.ALL, MessageContentType.TEXT, MessageChannel.IN_APP, text);
    }

    public Message sendTextToSelected(String senderId, List<String> recipientIds, String text) {
        return createMessage(senderId, recipientIds, RecipientScope.SELECTED, MessageContentType.TEXT, MessageChannel.IN_APP, text);
    }

    public Message sendTextToSingle(String senderId, String recipientId, String text) {
        List<String> singleList = new ArrayList<>();
        singleList.add(recipientId);
        return createMessage(senderId, singleList, RecipientScope.SINGLE, MessageContentType.TEXT, MessageChannel.IN_APP, text);
    }

    public Message sendVoiceToAll(String senderId, String voicePath) {
        List<String> allIds = team.getParticipants().stream()
            .map(Participant::getId)
            .collect(Collectors.toList());
        return createMessage(senderId, allIds, RecipientScope.ALL, MessageContentType.VOICE, MessageChannel.IN_APP, voicePath);
    }

    public Message sendImageViaMms(String senderId, List<String> recipientIds, String imagePath) {
        return createMessage(senderId, recipientIds, RecipientScope.SELECTED, MessageContentType.IMAGE, MessageChannel.MMS, imagePath);
    }

    public Message sendSmsToSingle(String senderId, String recipientId, String text) {
        List<String> singleList = new ArrayList<>();
        singleList.add(recipientId);
        return createMessage(senderId, singleList, RecipientScope.SINGLE, MessageContentType.TEXT, MessageChannel.SMS, text);
    }

    private Message createMessage(String senderId, List<String> recipientIds, RecipientScope scope, MessageContentType contentType, MessageChannel channel, String content) {
        String messageId = UUID.randomUUID().toString();
        Message message = new Message(messageId, senderId, recipientIds, scope, contentType, channel, content);
        messageHistory.add(message);
        return message;
    }

    public List<Message> getMessageHistory() {
        return new ArrayList<>(messageHistory);
    }

    public List<Message> getMessagesForParticipant(String participantId) {
        return messageHistory.stream()
            .filter(msg -> msg.getRecipientIds().contains(participantId))
            .collect(Collectors.toList());
    }
}