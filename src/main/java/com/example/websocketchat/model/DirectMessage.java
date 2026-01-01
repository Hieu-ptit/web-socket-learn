package com.example.websocketchat.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DirectMessage {

    private String id;
    private String content;
    private String senderId;
    private String senderName;
    private String recipientId;
    private String recipientName;
    private LocalDateTime timestamp;
    private boolean read;

    public DirectMessage(String content, String senderId, String senderName,
                         String recipientId, String recipientName) {
        this.id = java.util.UUID.randomUUID().toString();
        this.content = content;
        this.senderId = senderId;
        this.senderName = senderName;
        this.recipientId = recipientId;
        this.recipientName = recipientName;
        this.timestamp = LocalDateTime.now();
        this.read = false;
    }
}
