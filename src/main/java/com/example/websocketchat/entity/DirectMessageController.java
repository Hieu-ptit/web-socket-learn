package com.example.websocketchat.entity;

import com.example.websocketchat.model.DirectMessage;
import com.example.websocketchat.service.DirectMessageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequiredArgsConstructor
@Slf4j
public class DirectMessageController {

    private final SimpMessagingTemplate messagingTemplate;
    private final DirectMessageService directMessageService;

    @MessageMapping("/dm.send")
    public void sendDirectMessage(@Payload DirectMessage message) {
        // Set timestamp and ID
        message.setTimestamp(LocalDateTime.now());
        if (message.getId() == null) {
            message.setId(java.util.UUID.randomUUID().toString());
        }

        // Save to database/storage
        directMessageService.saveDirectMessage(message);

        log.info("Direct message from {} to {}: {}",
                message.getSenderName(), message.getRecipientName(), message.getContent());

        // Send to recipient's personal queue
        messagingTemplate.convertAndSendToUser(
                message.getRecipientId(),
                "/queue/messages",
                message
        );

        // Also send back to sender for confirmation
        messagingTemplate.convertAndSendToUser(
                message.getSenderId(),
                "/queue/messages",
                message
        );
    }
}
