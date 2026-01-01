package com.example.websocketchat.controller;

import com.example.websocketchat.model.ChatMessage;
import com.example.websocketchat.model.UserPresence;
import com.example.websocketchat.service.ChatService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Controller
@RequiredArgsConstructor
@Slf4j
public class ChatController {

    private final SimpMessagingTemplate messagingTemplate;
    private final ChatService chatService;

    @MessageMapping("/chat.sendMessage/{roomId}")
    @SendTo("/topic/room/{roomId}")
    public ChatMessage sendMessage(@Payload ChatMessage chatMessage,
                                   @DestinationVariable String roomId) {
        chatMessage.setRoomId(roomId);
        chatMessage.setTimestamp(LocalDateTime.now());

        // Save to database
        chatService.saveChatMessage(chatMessage);

        // Stop typing when message is sent
        chatService.stopTyping(roomId, chatMessage.getSender());

        log.info("Message sent by {} in room {}: {}",
                chatMessage.getSender(), roomId, chatMessage.getContent());

        // Broadcast online users update
        broadcastOnlineUsers(roomId);

        return chatMessage;
    }

    @MessageMapping("/chat.addUser/{roomId}")
    @SendTo("/topic/room/{roomId}")
    public ChatMessage addUser(@Payload ChatMessage chatMessage,
                               @DestinationVariable String roomId,
                               SimpMessageHeaderAccessor headerAccessor) {

        chatMessage.setRoomId(roomId);
        chatMessage.setTimestamp(LocalDateTime.now());

        // Add username to session
        Objects.requireNonNull(headerAccessor.getSessionAttributes()).put("username", chatMessage.getSender());
        headerAccessor.getSessionAttributes().put("roomId", roomId);

        // Add user to room
        chatService.addUserToRoom(roomId, chatMessage.getSender());

        // Save join event to database
        chatService.saveChatMessage(chatMessage);

        log.info("User {} joined room {}", chatMessage.getSender(), roomId);

        // Broadcast online users update
        broadcastOnlineUsers(roomId);

        return chatMessage;
    }

    @MessageMapping("/chat.typing/{roomId}")
    public void userTyping(@Payload ChatMessage chatMessage,
                          @DestinationVariable String roomId) {

        chatMessage.setRoomId(roomId);
        chatMessage.setType(ChatMessage.MessageType.TYPING);

        if (chatMessage.getType() == ChatMessage.MessageType.TYPING) {
            chatService.startTyping(roomId, chatMessage.getSender());
        } else {
            chatService.stopTyping(roomId, chatMessage.getSender());
        }

        // Broadcast to all users in the room except sender
        messagingTemplate.convertAndSend("/topic/room/" + roomId + "/typing", chatMessage);

        // Broadcast updated online users
        broadcastOnlineUsers(roomId);
    }

    @MessageMapping("/chat.stopTyping/{roomId}")
    public void userStopTyping(@Payload ChatMessage chatMessage,
                               @DestinationVariable String roomId) {

        chatMessage.setRoomId(roomId);
        chatMessage.setType(ChatMessage.MessageType.STOP_TYPING);

        chatService.stopTyping(roomId, chatMessage.getSender());

        messagingTemplate.convertAndSend("/topic/room/" + roomId + "/typing", chatMessage);

        // Broadcast updated online users
        broadcastOnlineUsers(roomId);
    }

    private void broadcastOnlineUsers(String roomId) {
        List<UserPresence> onlineUsers = chatService.getOnlineUsers(roomId);
        messagingTemplate.convertAndSend("/topic/room/" + roomId + "/users", onlineUsers);
    }
}
