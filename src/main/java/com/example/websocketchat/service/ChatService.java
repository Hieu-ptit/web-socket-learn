package com.example.websocketchat.service;

import com.example.websocketchat.entity.ChatHistory;
import com.example.websocketchat.entity.ChatRoom;
import com.example.websocketchat.model.ChatMessage;
import com.example.websocketchat.model.UserPresence;
import com.example.websocketchat.repository.ChatHistoryRepository;
import com.example.websocketchat.repository.ChatRoomRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChatService {
    
    private final ChatRoomRepository chatRoomRepository;
    private final ChatHistoryRepository chatHistoryRepository;
    
    // In-memory storage for online users per room
    private final Map<String, Set<String>> roomUsers = new ConcurrentHashMap<>();
    
    // In-memory storage for typing users per room
    private final Map<String, Set<String>> typingUsers = new ConcurrentHashMap<>();
    
    @Transactional
    public ChatRoom createRoom(String roomId, String roomName) {
        if (chatRoomRepository.existsByRoomId(roomId)) {
            return chatRoomRepository.findByRoomId(roomId).orElseThrow();
        }
        
        ChatRoom room = ChatRoom.builder()
                .roomId(roomId)
                .roomName(roomName)
                .build();
        
        return chatRoomRepository.save(room);
    }
    
    @Transactional
    public void saveChatMessage(ChatMessage message) {
        ChatHistory history = ChatHistory.builder()
                .roomId(message.getRoomId())
                .sender(message.getSender())
                .content(message.getContent())
                .messageType(message.getType().name())
                .build();
        
        chatHistoryRepository.save(history);
        log.info("Saved message from {} in room {}", message.getSender(), message.getRoomId());
    }
    
    public List<ChatHistory> getChatHistory(String roomId) {
        return chatHistoryRepository.findByRoomIdOrderBySentAtAsc(roomId);
    }
    
    public void addUserToRoom(String roomId, String username) {
        roomUsers.computeIfAbsent(roomId, k -> ConcurrentHashMap.newKeySet()).add(username);
        log.info("User {} joined room {}. Total users: {}", username, roomId, roomUsers.get(roomId).size());
    }
    
    public void removeUserFromRoom(String roomId, String username) {
        Set<String> users = roomUsers.get(roomId);
        if (users != null) {
            users.remove(username);
            log.info("User {} left room {}. Remaining users: {}", username, roomId, users.size());
            
            if (users.isEmpty()) {
                roomUsers.remove(roomId);
            }
        }
        
        // Also remove from typing users
        stopTyping(roomId, username);
    }
    
    public Set<String> getRoomUsers(String roomId) {
        return new HashSet<>(roomUsers.getOrDefault(roomId, Collections.emptySet()));
    }
    
    public void startTyping(String roomId, String username) {
        typingUsers.computeIfAbsent(roomId, k -> ConcurrentHashMap.newKeySet()).add(username);
        log.debug("User {} started typing in room {}", username, roomId);
    }
    
    public void stopTyping(String roomId, String username) {
        Set<String> typing = typingUsers.get(roomId);
        if (typing != null) {
            typing.remove(username);
            log.debug("User {} stopped typing in room {}", username, roomId);
            
            if (typing.isEmpty()) {
                typingUsers.remove(roomId);
            }
        }
    }
    
    public Set<String> getTypingUsers(String roomId) {
        return new HashSet<>(typingUsers.getOrDefault(roomId, Collections.emptySet()));
    }
    
    public List<UserPresence> getOnlineUsers(String roomId) {
        Set<String> users = getRoomUsers(roomId);
        Set<String> typing = getTypingUsers(roomId);
        
        List<UserPresence> presences = new ArrayList<>();
        for (String user : users) {
            UserPresence presence = UserPresence.builder()
                    .username(user)
                    .roomId(roomId)
                    .status(typing.contains(user) ? "TYPING" : "ONLINE")
                    .lastActive(System.currentTimeMillis())
                    .build();
            presences.add(presence);
        }
        
        return presences;
    }
    
    public List<ChatRoom> getAllRooms() {
        return chatRoomRepository.findAll();
    }
}
