package com.chat_backend.chat.dtos.response;

import lombok.Data;
import java.util.List;

@Data
public class ChatInitDataDTO {
    private UserSummaryDTO currentUser; // Datos del usuario actual
    private List<ChatSummaryDTO> chats; // Lista de chats
    private List<NotificationDTO> unreadNotifications; // Notificaciones sin leer
    private Integer totalUnreadMessages; // Total de mensajes sin leer
}