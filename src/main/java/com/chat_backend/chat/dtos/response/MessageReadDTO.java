package com.chat_backend.chat.dtos.response;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class MessageReadDTO {
    private Long id;
    private Long messageId;
    private Long userId;
    private LocalDateTime readAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
