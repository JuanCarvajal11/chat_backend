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
public class ChatMessageDTO {
    private Long id;
    private Long chatId;
    private Long senderId;
    private String senderName; // Nombre del remitente
    private String content;
    private String status; // sent, delivered, read
    private LocalDateTime createdAt;
    private Long replyToId; // Para responder mensajes
}