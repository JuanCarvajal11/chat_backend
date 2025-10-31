package com.chat_backend.chat.services.impl;

import com.chat_backend.chat.dtos.request.CreateMessageDTO;
import com.chat_backend.chat.dtos.response.MessageDTO;
import com.chat_backend.chat.entities.Attachment;
import com.chat_backend.chat.entities.Message;
import com.chat_backend.chat.entities.Chat;
import com.chat_backend.chat.entities.User;
import com.chat_backend.chat.exception.ResourceNotFoundException;
import com.chat_backend.chat.repositories.MessageRepository;
import com.chat_backend.chat.repositories.ChatUserRepository;
import com.chat_backend.chat.repositories.ChatRepository;
import com.chat_backend.chat.repositories.UserRepository;
import com.chat_backend.chat.services.IMessageService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class MessageService implements IMessageService {

    private final MessageRepository messageRepository;
    private final ChatUserRepository chatUserRepository;
    private final ChatRepository chatRepository;
    private final UserRepository userRepository;
    private final OfflineNotification offlineNotificationService;

    @Override
    @Transactional
    public MessageDTO sendMessage(CreateMessageDTO dto) {
        log.debug("Enviando mensaje desde DTO: chatId={}, userId={}", dto.getChatId(), dto.getUserId());

        // Buscar chat
        Chat chat = chatRepository.findById(dto.getChatId())
                .orElseThrow(() -> new ResourceNotFoundException("Chat no encontrado: " + dto.getChatId()));

        // Buscar usuario
        User sender = userRepository.findById(dto.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + dto.getUserId()));

        // Convertir DTO a entidad
        Message message = dto.toEntity(chat, sender);

        // Usar el método principal
        return sendMessage(message, sender);
    }

    @Override
    @Transactional
    public MessageDTO sendMessage(Message message, User sender) {
        // Validaciones
        validateMessage(message, sender);

        // Configurar mensaje
        message.setUser(sender);
        message.setStatus("sent");
        message.setCreatedAt(LocalDateTime.now());
        message.setUpdatedAt(LocalDateTime.now());

        // Guardar en base de datos
        Message saved = messageRepository.save(message);
        log.info("Mensaje {} guardado en chat {} por usuario {}",
                saved.getId(), saved.getChat().getId(), sender.getId());

        // Notificar a usuarios offline
        notifyOfflineUsers(saved);

        return mapToResponse(saved);
    }

    @Override
    public List<MessageDTO> getMessagesByChatId(Long chatId) {
        log.debug("Obteniendo mensajes del chat: {}", chatId);

        Chat chat = chatRepository.findById(chatId)
                .orElseThrow(() -> new ResourceNotFoundException("Chat no encontrado: " + chatId));

        return getMessagesByChat(chat);
    }

    @Override
    public List<MessageDTO> getMessagesByChat(Chat chat) {
        if (chat == null || chat.getId() == null) {
            throw new IllegalArgumentException("Chat inválido");
        }

        return messageRepository.findByChat(chat)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<MessageDTO> getMessageById(Long id) {
        if (id == null) {
            log.warn("Intento de buscar mensaje con ID null");
            return Optional.empty();
        }

        return messageRepository.findById(id).map(this::mapToResponse);
    }

    @Override
    public List<MessageDTO> getMessagesByUserId(Long userId) {
        log.debug("Obteniendo mensajes del usuario: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + userId));

        return getMessagesByUser(user);
    }

    @Override
    public List<MessageDTO> getMessagesByUser(User user) {
        if (user == null || user.getId() == null) {
            throw new IllegalArgumentException("Usuario inválido");
        }

        return messageRepository.findByUser(user)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public MessageDTO updateMessageStatus(Long messageId, String newStatus) {
        log.debug("Actualizando estado del mensaje {} a {}", messageId, newStatus);

        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new ResourceNotFoundException("Mensaje no encontrado: " + messageId));

        // Validar transición de estado
        if (!isValidStatusTransition(message.getStatus(), newStatus)) {
            throw new IllegalArgumentException("Transición de estado inválida: "
                    + message.getStatus() + " -> " + newStatus);
        }

        message.setStatus(newStatus);
        message.setUpdatedAt(LocalDateTime.now());

        Message updated = messageRepository.save(message);
        log.info("Estado del mensaje {} actualizado a: {}", messageId, newStatus);

        return mapToResponse(updated);
    }

    // ========== MÉTODOS PRIVADOS ==========

    /**
     * Validar mensaje antes de guardar
     */
    private void validateMessage(Message message, User sender) {
        if (message.getChat() == null) {
            throw new IllegalArgumentException("Chat obligatorio");
        }

        if (sender == null) {
            throw new IllegalArgumentException("Usuario obligatorio");
        }

        // Verificar que el usuario pertenece al chat
        boolean belongs = chatUserRepository.findByChatAndUser(message.getChat(), sender).isPresent();
        if (!belongs) {
            throw new IllegalArgumentException("El usuario no pertenece al chat");
        }

        // Validar que el mensaje tenga contenido o attachments
        if ((message.getContent() == null || message.getContent().isBlank())
                && (message.getAttachments() == null || message.getAttachments().isEmpty())) {
            throw new IllegalArgumentException("Mensaje vacío: se requiere contenido o attachment");
        }
    }

    /**
     * Notificar usuarios offline
     */
    private void notifyOfflineUsers(Message message) {
        try {
            offlineNotificationService.notifyOfflineUsers(message);
        } catch (Exception e) {
            log.error("Error al notificar usuarios offline del mensaje {}: {}",
                    message.getId(), e.getMessage());
            // No lanzamos la excepción para que el mensaje se envíe igual
        }
    }

    /**
     * Validar transiciones de estado válidas
     * sent -> delivered -> read
     */
    private boolean isValidStatusTransition(String currentStatus, String newStatus) {
        if (currentStatus == null || newStatus == null) {
            return false;
        }

        return switch (currentStatus) {
            case "sent" -> "delivered".equals(newStatus) || "read".equals(newStatus);
            case "delivered" -> "read".equals(newStatus);
            case "read" -> false; // No se puede cambiar desde read
            default -> false;
        };
    }

    /**
     * Mapeo de entidad a DTO
     */
    private MessageDTO mapToResponse(Message message) {
        MessageDTO dto = new MessageDTO();
        dto.setId(message.getId());
        dto.setChatId(message.getChat().getId());
        dto.setSenderId(message.getUser().getId());
        dto.setContent(message.getContent());
        dto.setStatus(message.getStatus());
        dto.setCreatedAt(message.getCreatedAt());
        dto.setUpdatedAt(message.getUpdatedAt());
        dto.setDeletedAt(message.getDeletedAt());

        // Mapear IDs de attachments
        if (message.getAttachments() != null && !message.getAttachments().isEmpty()) {
            dto.setAttachmentIds(
                    message.getAttachments().stream()
                            .map(Attachment::getId)
                            .collect(Collectors.toList())
            );
        } else {
            dto.setAttachmentIds(List.of());
        }

        // Si tiene replyTo, incluir su ID
        if (message.getReplyTo() != null) {
            dto.setReplyToId(message.getReplyTo().getId());
        }

        return dto;
    }
}