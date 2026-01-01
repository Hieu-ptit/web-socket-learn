package com.example.websocketchat.listener;

import com.example.websocketchat.model.ChatMessage;
import com.example.websocketchat.service.ChatService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
@Slf4j
public class WebSocketEventListener {
    
    private final SimpMessageSendingOperations messagingTemplate;
    private final ChatService chatService;
    
    @EventListener
    public void handleWebSocketConnectListener(SessionConnectedEvent event) {
        log.info("Received a new web socket connection");
    }
    
    @EventListener
    public void handleWebSocketDisconnectListener(SessionDisconnectEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());

        String username = (String) headerAccessor.getSessionAttributes().get("username");
        String roomId = (String) headerAccessor.getSessionAttributes().get("roomId");

        if (username != null && roomId != null) {
            log.info("User {} disconnected from room {}", username, roomId);

            // Remove user from room
            chatService.removeUserFromRoom(roomId, username);

            // Create leave message
            ChatMessage chatMessage = ChatMessage.builder()
                    .type(ChatMessage.MessageType.LEAVE)
                    .sender(username)
                    .roomId(roomId)
                    .timestamp(LocalDateTime.now())
                    .build();

            // Save leave event to database
            chatService.saveChatMessage(chatMessage);

            // Broadcast leave message to other users
            messagingTemplate.convertAndSend("/topic/room/" + roomId, chatMessage);

            // Broadcast updated online users
            messagingTemplate.convertAndSend(
                    "/topic/room/" + roomId + "/users",
                    chatService.getOnlineUsers(roomId)
            );
        }
    }
}
