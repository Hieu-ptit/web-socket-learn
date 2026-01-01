package com.example.websocketchat.controller;

import com.example.websocketchat.entity.ChatHistory;
import com.example.websocketchat.entity.ChatRoom;
import com.example.websocketchat.model.UserPresence;
import com.example.websocketchat.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class RoomController {
    
    private final ChatService chatService;
    
    @PostMapping("/rooms")
    public ResponseEntity<ChatRoom> createRoom(@RequestParam String roomId, 
                                              @RequestParam String roomName) {
        ChatRoom room = chatService.createRoom(roomId, roomName);
        return ResponseEntity.ok(room);
    }
    
    @GetMapping("/rooms")
    public ResponseEntity<List<ChatRoom>> getAllRooms() {
        List<ChatRoom> rooms = chatService.getAllRooms();
        return ResponseEntity.ok(rooms);
    }
    
    @GetMapping("/rooms/{roomId}/history")
    public ResponseEntity<List<ChatHistory>> getChatHistory(@PathVariable String roomId) {
        List<ChatHistory> history = chatService.getChatHistory(roomId);
        return ResponseEntity.ok(history);
    }
    
    @GetMapping("/rooms/{roomId}/users")
    public ResponseEntity<Set<String>> getRoomUsers(@PathVariable String roomId) {
        Set<String> users = chatService.getRoomUsers(roomId);
        return ResponseEntity.ok(users);
    }
    
    @GetMapping("/rooms/{roomId}/online-users")
    public ResponseEntity<List<UserPresence>> getOnlineUsers(@PathVariable String roomId) {
        List<UserPresence> users = chatService.getOnlineUsers(roomId);
        return ResponseEntity.ok(users);
    }
}
