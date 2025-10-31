package com.chat_backend.chat.dtos.response;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class MessageDeletionDTO {
    private Long id;
    private Long messageId;
    private Long userId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
