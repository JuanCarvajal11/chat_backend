package com.chat_backend.chat.controllers;

import com.chat_backend.chat.dtos.response.NotificationDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

@Controller
@RequiredArgsConstructor
public class NotificationWebSocketController {

    private final SimpMessagingTemplate messagingTemplate;

    public void sendNotification(Long userId, NotificationDTO notificationDTO) {
        messagingTemplate.convertAndSend(
                "/topic/notifications." + userId,
                notificationDTO
        );
    }
}
