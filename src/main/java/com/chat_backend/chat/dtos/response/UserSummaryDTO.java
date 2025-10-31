package com.chat_backend.chat.dtos.response;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class UserSummaryDTO {
    private Long id;
    private String name;
    private String email;
    private String avatarUrl;
    private String status; // "online" o "offline"
    private LocalDateTime lastSeenAt;
}