package com.szukajmysie.model;

import java.time.LocalDateTime;
import java.util.List;

public class Message {
    private String id;
    private String senderId;
    private List<String> recipientIds;
    private RecipientScope scope;
    private MessageContentType contentType;
    private MessageChannel channel;
    private String content;
    private LocalDateTime timestamp;

    public Message(String id, String senderId, List<String> recipientIds, RecipientScope scope, MessageContentType contentType, MessageChannel channel, String content) {
        this.id = id;
        this.senderId = senderId;
        this.recipientIds = recipientIds;
        this.scope = scope;
        this.contentType = contentType;
        this.channel = channel;
        this.content = content;
        this.timestamp = LocalDateTime.now();
    }

    public String getId() { return id; }
    public String getSenderId() { return senderId; }
    public List<String> getRecipientIds() { return recipientIds; }
    public RecipientScope getScope() { return scope; }
    public MessageContentType getContentType() { return contentType; }
    public MessageChannel getChannel() { return channel; }
    public String getContent() { return content; }
    public LocalDateTime getTimestamp() { return timestamp; }
}