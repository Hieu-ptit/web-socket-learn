package com.example.websocketchat.service;

import com.example.websocketchat.model.DirectMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
@Service
@Slf4j
public class DirectMessageService {
    // In-memory storage (replace with database in production)
    private final Map<String, List<DirectMessage>> messageStore = new ConcurrentHashMap<>();

    public void saveDirectMessage(DirectMessage message) {
        String conversationKey = getConversationKey(message.getSenderId(), message.getRecipientId());

        messageStore.computeIfAbsent(conversationKey, k -> new ArrayList<>()).add(message);

        log.info("Saved direct message: {}", message.getId());
    }

    public List<DirectMessage> getConversation(String userId1, String userId2) {
        String conversationKey = getConversationKey(userId1, userId2);
        return messageStore.getOrDefault(conversationKey, new ArrayList<>());
    }

    public List<DirectMessage> getUnreadMessages(String userId) {
        return messageStore.values().stream()
                .flatMap(List::stream)
                .filter(msg -> msg.getRecipientId().equals(userId) && !msg.isRead())
                .collect(Collectors.toList());
    }

    public void markAsRead(String messageId, String userId) {
        messageStore.values().stream()
                .flatMap(List::stream)
                .filter(msg -> msg.getId().equals(messageId) && msg.getRecipientId().equals(userId))
                .findFirst()
                .ifPresent(msg -> {
                    msg.setRead(true);
                    log.info("Marked message {} as read", messageId);
                });
    }

    private String getConversationKey(String userId1, String userId2) {
        // Create consistent key regardless of user order
        List<String> ids = Arrays.asList(userId1, userId2);
        Collections.sort(ids);
        return String.join("_", ids);
    }
}
