package com.chat_backend.chat.dtos.websocket;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MessageStatusDTO {
    private Long messageId;
    private Long userId;
    private String status; // sent, delivered, read
    private LocalDateTime timestamp;
}