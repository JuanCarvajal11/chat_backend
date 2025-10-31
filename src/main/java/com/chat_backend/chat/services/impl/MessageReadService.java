package com.chat_backend.chat.services.impl;

import com.chat_backend.chat.dtos.response.MessageReadDTO;
import com.chat_backend.chat.entities.Message;
import com.chat_backend.chat.entities.MessageRead;
import com.chat_backend.chat.entities.User;
import com.chat_backend.chat.exception.ResourceNotFoundException;
import com.chat_backend.chat.repositories.MessageReadRepository;
import com.chat_backend.chat.repositories.ChatUserRepository;
import com.chat_backend.chat.repositories.MessageRepository;
import com.chat_backend.chat.repositories.UserRepository;
import com.chat_backend.chat.services.IMessageReadService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class MessageReadService implements IMessageReadService {

    private final MessageReadRepository messageReadRepository;
    private final ChatUserRepository chatUserRepository;
    private final MessageRepository messageRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public void markAsRead(Long messageId, Long userId) {
        log.debug("Marcando mensaje {} como leído por usuario {}", messageId, userId);

        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new ResourceNotFoundException("Mensaje no encontrado: " + messageId));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + userId));

        markAsRead(message, user);
    }

    @Override
    @Transactional
    public MessageReadDTO markAsRead(Message message, User user) {
        if (message == null || user == null) {
            throw new IllegalArgumentException("Mensaje y usuario obligatorios");
        }

        // Verificar que el usuario pertenece al chat
        boolean belongs = chatUserRepository.findByChatAndUser(message.getChat(), user).isPresent();
        if (!belongs) {
            throw new IllegalArgumentException("El usuario no pertenece al chat");
        }

        // Verificar si ya existe
        Optional<MessageRead> existing = messageReadRepository.findByMessageAndUser(message, user);

        if (existing.isPresent()) {
            log.debug("Mensaje {} ya marcado como leído por usuario {}", message.getId(), user.getId());
            return mapToDTO(existing.get());
        }

        // Crear nuevo registro
        MessageRead newRead = new MessageRead();
        newRead.setMessage(message);
        newRead.setUser(user);
        newRead.setReadAt(LocalDateTime.now());
        newRead.setCreatedAt(LocalDateTime.now());
        newRead.setUpdatedAt(LocalDateTime.now());

        MessageRead saved = messageReadRepository.save(newRead);
        log.info("Mensaje {} marcado como leído por usuario {}", message.getId(), user.getId());

        return mapToDTO(saved);
    }

    @Override
    public List<MessageReadDTO> getReadsByMessage(Message message) {
        if (message == null || message.getId() == null) {
            throw new IllegalArgumentException("Mensaje inválido");
        }

        return messageReadRepository.findByMessage(message)
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    @Override
    public List<MessageReadDTO> getReadsByUser(User user) {
        if (user == null || user.getId() == null) {
            throw new IllegalArgumentException("Usuario inválido");
        }

        return messageReadRepository.findByUser(user)
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    @Override
    public Optional<MessageReadDTO> getReadByMessageAndUser(Message message, User user) {
        if (message == null || user == null) {
            return Optional.empty();
        }

        return messageReadRepository.findByMessageAndUser(message, user)
                .map(this::mapToDTO);
    }

    private MessageReadDTO mapToDTO(MessageRead read) {
        MessageReadDTO dto = new MessageReadDTO();
        dto.setId(read.getId());
        dto.setMessageId(read.getMessage().getId());
        dto.setUserId(read.getUser().getId());
        dto.setReadAt(read.getReadAt());
        dto.setCreatedAt(read.getCreatedAt());
        dto.setUpdatedAt(read.getUpdatedAt());
        return dto;
    }
}