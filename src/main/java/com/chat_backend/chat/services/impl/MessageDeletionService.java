package com.chat_backend.chat.services.impl;

import com.chat_backend.chat.dtos.response.MessageDeletionDTO;
import com.chat_backend.chat.entities.Message;
import com.chat_backend.chat.entities.MessageDeletion;
import com.chat_backend.chat.entities.User;
import com.chat_backend.chat.exception.ResourceNotFoundException;
import com.chat_backend.chat.repositories.MessageDeletionRepository;
import com.chat_backend.chat.repositories.ChatUserRepository;
import com.chat_backend.chat.repositories.MessageRepository;
import com.chat_backend.chat.repositories.UserRepository;
import com.chat_backend.chat.services.IMessageDeletionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class MessageDeletionService implements IMessageDeletionService {

    private final MessageDeletionRepository messageDeletionRepository;
    private final ChatUserRepository chatUserRepository;
    private final MessageRepository messageRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public void deleteMessageForUser(Long messageId, Long userId) {
        log.debug("Eliminando mensaje {} para usuario {}", messageId, userId);

        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new ResourceNotFoundException("Mensaje no encontrado: " + messageId));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + userId));

        deleteMessageForUser(message, user);
    }

    @Override
    @Transactional
    public MessageDeletionDTO deleteMessageForUser(Message message, User user) {
        if (message == null || user == null) {
            throw new IllegalArgumentException("Mensaje y usuario obligatorios");
        }

        // Verificar que el usuario pertenece al chat
        boolean belongs = chatUserRepository.findByChatAndUser(message.getChat(), user).isPresent();
        if (!belongs) {
            throw new IllegalArgumentException("El usuario no pertenece al chat");
        }

        // Buscar o crear eliminación
        MessageDeletion deletion = messageDeletionRepository.findByMessageAndUser(message, user)
                .orElseGet(() -> {
                    MessageDeletion newDeletion = new MessageDeletion();
                    newDeletion.setMessage(message);
                    newDeletion.setUser(user);
                    newDeletion.setCreatedAt(LocalDateTime.now());
                    newDeletion.setUpdatedAt(LocalDateTime.now());

                    MessageDeletion saved = messageDeletionRepository.save(newDeletion);
                    log.info("Mensaje {} eliminado para usuario {}", message.getId(), user.getId());
                    return saved;
                });

        return mapToDTO(deletion);
    }

    @Override
    public List<Long> getDeletedMessageIdsByUserId(Long userId) {
        log.debug("Obteniendo IDs de mensajes eliminados del usuario: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + userId));

        return messageDeletionRepository.findByUser(user).stream()
                .map(deletion -> deletion.getMessage().getId())
                .collect(Collectors.toList());
    }

    @Override
    public List<MessageDeletionDTO> getDeletionsByMessage(Message message) {
        if (message == null || message.getId() == null) {
            throw new IllegalArgumentException("Mensaje inválido");
        }

        return messageDeletionRepository.findByMessage(message)
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    @Override
    public List<MessageDeletionDTO> getDeletionsByUser(User user) {
        if (user == null || user.getId() == null) {
            throw new IllegalArgumentException("Usuario inválido");
        }

        return messageDeletionRepository.findByUser(user)
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    @Override
    public Optional<MessageDeletionDTO> getDeletionByMessageAndUser(Message message, User user) {
        if (message == null || user == null) {
            return Optional.empty();
        }

        return messageDeletionRepository.findByMessageAndUser(message, user)
                .map(this::mapToDTO);
    }

    private MessageDeletionDTO mapToDTO(MessageDeletion deletion) {
        MessageDeletionDTO dto = new MessageDeletionDTO();
        dto.setId(deletion.getId());
        dto.setMessageId(deletion.getMessage().getId());
        dto.setUserId(deletion.getUser().getId());
        dto.setCreatedAt(deletion.getCreatedAt());
        dto.setUpdatedAt(deletion.getUpdatedAt());
        return dto;
    }
}