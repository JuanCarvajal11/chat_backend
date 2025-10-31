package com.chat_backend.chat.dtos.response;

import lombok.Data;
import java.util.List;

@Data
public class NotificationsDTO {
    private List<NotificationDTO> notifications;
    private Integer unreadCount;
}