package com.chat_backend.chat.services.impl;

import com.chat_backend.chat.dtos.request.CreateNotificationDTO;
import com.chat_backend.chat.dtos.response.NotificationDTO;
import com.chat_backend.chat.entities.Notification;
import com.chat_backend.chat.entities.User;
import com.chat_backend.chat.exception.ResourceNotFoundException;
import com.chat_backend.chat.repositories.NotificationRepository;
import com.chat_backend.chat.repositories.UserRepository;
import com.chat_backend.chat.controllers.NotificationWebSocketController;
import com.chat_backend.chat.services.INotificationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService implements INotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final NotificationWebSocketController notificationWebSocketController;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public NotificationDTO sendNotification(CreateNotificationDTO dto) {
        log.info("Creando notificacion para usuario: {}", dto.getUserId());

        // Validar usuario
        User user = userRepository.findById(dto.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + dto.getUserId()));

        // Crear estructura de datos JSON
        String dataJson = buildDataJson(dto);

        // Crear entidad
        Notification notification = new Notification();
        notification.setUser(user);
        notification.setType(dto.getType());
        notification.setData(dataJson);
        notification.setRead(false);
        notification.setCreatedAt(LocalDateTime.now());

        // Guardar en BD
        Notification saved = notificationRepository.save(notification);
        log.info("Notificacion {} creada para usuario {}", saved.getId(), user.getId());

        // Mapear a DTO
        NotificationDTO responseDTO = mapToDTO(saved);

        // Intentar enviar por WebSocket
        sendViaWebSocket(user.getId(), responseDTO);

        return responseDTO;
    }

    // ========== METODOS PRIVADOS ==========

    private String buildDataJson(CreateNotificationDTO dto) {
        Map<String, Object> dataMap = new HashMap<>();

        if (dto.getTitle() != null) {
            dataMap.put("title", dto.getTitle());
        }

        if (dto.getMessage() != null) {
            dataMap.put("message", dto.getMessage());
        }

        if (dto.getRelatedId() != null) {
            dataMap.put("relatedId", dto.getRelatedId());
        }

        try {
            return objectMapper.writeValueAsString(dataMap);
        } catch (Exception e) {
            log.error("Error al convertir data a JSON: {}", e.getMessage());
            return "{}";
        }
    }

    private void sendViaWebSocket(Long userId, NotificationDTO dto) {
        try {
            notificationWebSocketController.sendNotification(userId, dto);
            log.debug("Notificacion enviada por WebSocket al usuario {}", userId);
        } catch (Exception e) {
            log.debug("Usuario {} offline, notificacion guardada en BD", userId);
        }
    }

    private NotificationDTO mapToDTO(Notification notification) {
        NotificationDTO dto = new NotificationDTO();
        dto.setId(notification.getId());
        dto.setUserId(notification.getUser().getId());
        dto.setType(notification.getType());
        dto.setData(notification.getData());
        dto.setRead(notification.getRead());
        dto.setCreatedAt(notification.getCreatedAt());
        return dto;
    }
}