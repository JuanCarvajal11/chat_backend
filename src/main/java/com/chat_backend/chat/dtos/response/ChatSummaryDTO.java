package com.chat_backend.chat.dtos.response;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ChatSummaryDTO {
    private Long chatId;
    private String chatName; // Nombre del chat o del otro usuario
    private String chatType; // "individual" o "group"
    private List<UserSummaryDTO> participants; // Otros usuarios del chat
    private MessageDTO lastMessage; // Último mensaje del chat
    private Integer unreadCount; // Mensajes sin leer en este chat
    private LocalDateTime lastActivity; // Fecha del último mensaje
}