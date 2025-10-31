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
public class TypingIndicatorDTO {
    private Long chatId;
    private Long userId;
    private String userName;
    private Boolean typing;
    private LocalDateTime timestamp;
}