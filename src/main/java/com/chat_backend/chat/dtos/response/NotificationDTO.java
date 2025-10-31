package com.chat_backend.chat.dtos.response;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class NotificationDTO {
    private Long id;
    private Long userId;
    private String type; // message, group_invite, reply
    private String data; // JSON en string
    private Boolean read;
    private LocalDateTime createdAt;
}
