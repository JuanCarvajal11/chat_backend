package com.chat_backend.chat.services.impl;

import com.chat_backend.chat.dtos.request.CreateNotificationDTO;
import com.chat_backend.chat.dtos.response.NotificationDTO;
import com.chat_backend.chat.entities.ChatUser;
import com.chat_backend.chat.entities.Message;
import com.chat_backend.chat.repositories.ChatUserRepository;
import com.chat_backend.chat.services.INotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class OfflineNotification {

    private final INotificationService notificationService;
    private final ChatUserRepository chatUserRepository;
    private final PresenceService presenceService;

    /**
     * Enviar notificaciones a usuarios offline cuando reciben un mensaje
     */
    public void notifyOfflineUsers(Message message) {
        try {
            // Obtener todos los usuarios del chat
            List<ChatUser> chatUsers = chatUserRepository.findByChatId(message.getChat().getId());

            log.debug("Chat {}: Total usuarios: {}", message.getChat().getId(), chatUsers.size());

            // Filtrar usuarios offline (excepto el remitente)
            List<Long> offlineUserIds = chatUsers.stream()
                    .map(cu -> cu.getUser().getId())
                    .filter(userId -> !userId.equals(message.getUser().getId())) // Excluir remitente
                    .filter(userId -> !presenceService.isUserOnline(userId)) // Solo offline
                    .toList();

            if (offlineUserIds.isEmpty()) {
                log.debug("No hay usuarios offline en el chat {}", message.getChat().getId());
                return;
            }

            log.info("Notificando a {} usuarios offline del chat {}",
                    offlineUserIds.size(), message.getChat().getId());

            // Enviar notificacion a cada usuario offline
            offlineUserIds.forEach(userId -> sendNotificationToUser(userId, message));

        } catch (Exception e) {
            log.error("Error al notificar usuarios offline del mensaje {}: {}",
                    message.getId(), e.getMessage(), e);
        }
    }

    /**
     * Obtener cantidad de usuarios online en un chat
     */
    public int getOnlineUsersCount(Long chatId) {
        try {
            List<ChatUser> chatUsers = chatUserRepository.findByChatId(chatId);

            return (int) chatUsers.stream()
                    .map(cu -> cu.getUser().getId())
                    .filter(presenceService::isUserOnline)
                    .count();

        } catch (Exception e) {
            log.error("Error al contar usuarios online del chat {}: {}", chatId, e.getMessage());
            return 0;
        }
    }

    /**
     * Obtener lista de IDs de usuarios online en un chat
     */
    public List<Long> getOnlineUserIds(Long chatId) {
        try {
            List<ChatUser> chatUsers = chatUserRepository.findByChatId(chatId);

            return chatUsers.stream()
                    .map(cu -> cu.getUser().getId())
                    .filter(presenceService::isUserOnline)
                    .toList();

        } catch (Exception e) {
            log.error("Error al obtener usuarios online del chat {}: {}", chatId, e.getMessage());
            return List.of();
        }
    }

    // ========== METODOS PRIVADOS ==========

    private void sendNotificationToUser(Long userId, Message message) {
        try {
            CreateNotificationDTO notificationDTO = new CreateNotificationDTO();
            notificationDTO.setUserId(userId);
            notificationDTO.setType("NEW_MESSAGE");
            notificationDTO.setTitle(buildNotificationTitle(message));
            notificationDTO.setMessage(truncateMessage(message.getContent()));
            notificationDTO.setRelatedId(message.getId());

            NotificationDTO saved = notificationService.sendNotification(notificationDTO);
            log.debug("Notificacion {} enviada al usuario offline {}", saved.getId(), userId);

        } catch (Exception e) {
            log.error("Error al enviar notificacion al usuario {}: {}", userId, e.getMessage());
        }
    }

    private String buildNotificationTitle(Message message) {
        String senderName = message.getUser().getName() != null
                ? message.getUser().getName()
                : "Usuario " + message.getUser().getId();
        return "Nuevo mensaje de " + senderName;
    }

    private String truncateMessage(String content) {
        if (content == null || content.isBlank()) {
            return "Nuevo mensaje";
        }

        if (content.startsWith("[ARCHIVO]")) {
            return "Te han enviado un archivo";
        }

        int maxLength = 50;
        if (content.length() <= maxLength) {
            return content;
        }

        return content.substring(0, maxLength).trim() + "...";
    }
}