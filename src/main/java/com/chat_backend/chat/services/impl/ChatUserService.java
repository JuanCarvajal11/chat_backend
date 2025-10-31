package com.chat_backend.chat.services.impl;

import com.chat_backend.chat.dtos.request.AddUserToChatDTO;
import com.chat_backend.chat.dtos.response.ChatUserDTO;
import com.chat_backend.chat.entities.Chat;
import com.chat_backend.chat.entities.ChatUser;
import com.chat_backend.chat.entities.User;
import com.chat_backend.chat.exception.ResourceNotFoundException;
import com.chat_backend.chat.repositories.ChatRepository;
import com.chat_backend.chat.repositories.ChatUserRepository;
import com.chat_backend.chat.repositories.UserRepository;
import com.chat_backend.chat.services.IChatUserService;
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
public class ChatUserService implements IChatUserService {

    private final ChatUserRepository chatUserRepository;
    private final ChatRepository chatRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public ChatUserDTO addUserToChat(AddUserToChatDTO dto) {
        log.info("Agregando usuario {} al chat {}", dto.getUserId(), dto.getChatId());

        Chat chat = getChatOrThrow(dto.getChatId());
        User user = getUserOrThrow(dto.getUserId());

        // Validar restricciones de chat individual
        validateChatCapacity(chat);

        // Verificar si ya existe
        Optional<ChatUser> existing = chatUserRepository.findByChatAndUser(chat, user);
        if (existing.isPresent()) {
            log.debug("Usuario {} ya pertenece al chat {}", dto.getUserId(), dto.getChatId());
            return mapToDTO(existing.get());
        }

        // Crear relación
        ChatUser chatUser = new ChatUser();
        chatUser.setChat(chat);
        chatUser.setUser(user);
        chatUser.setCreatedAt(LocalDateTime.now());
        chatUser.setUpdatedAt(LocalDateTime.now());

        ChatUser saved = chatUserRepository.save(chatUser);
        log.info("Usuario {} agregado al chat {} exitosamente", dto.getUserId(), dto.getChatId());

        return mapToDTO(saved);
    }

    @Override
    @Transactional
    public void removeUserFromChat(Long chatId, Long userId) {
        log.info("Removiendo usuario {} del chat {}", userId, chatId);

        Chat chat = getChatOrThrow(chatId);
        User user = getUserOrThrow(userId);

        ChatUser chatUser = chatUserRepository.findByChatAndUser(chat, user)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Usuario " + userId + " no pertenece al chat " + chatId));

        chatUserRepository.delete(chatUser);
        log.info("Usuario {} removido del chat {} exitosamente", userId, chatId);
    }

    @Override
    public List<ChatUserDTO> getUsersByChatId(Long chatId) {
        log.debug("Obteniendo usuarios del chat: {}", chatId);

        Chat chat = getChatOrThrow(chatId);

        return chatUserRepository.findByChat(chat).stream()
                .map(this::mapToDTO)
                .toList();
    }

    @Override
    public List<ChatUserDTO> getChatsByUserId(Long userId) {
        log.debug("Obteniendo chats del usuario: {}", userId);

        User user = getUserOrThrow(userId);

        return chatUserRepository.findByUser(user).stream()
                .map(this::mapToDTO)
                .toList();
    }

    @Override
    public Optional<ChatUserDTO> getByChatAndUser(Long chatId, Long userId) {
        log.debug("Buscando relacion chat {} - usuario {}", chatId, userId);

        Chat chat = getChatOrThrow(chatId);
        User user = getUserOrThrow(userId);

        return chatUserRepository.findByChatAndUser(chat, user)
                .map(this::mapToDTO);
    }

    // ========== METODOS PRIVADOS ==========

    private void validateChatCapacity(Chat chat) {
        if ("individual".equalsIgnoreCase(chat.getType())) {
            List<ChatUser> users = chatUserRepository.findByChat(chat);
            if (users.size() >= 2) {
                throw new IllegalArgumentException(
                        "Un chat individual no puede tener mas de 2 usuarios");
            }
        }
    }

    private Chat getChatOrThrow(Long chatId) {
        return chatRepository.findById(chatId)
                .orElseThrow(() -> new ResourceNotFoundException("Chat no encontrado: " + chatId));
    }

    private User getUserOrThrow(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + userId));
    }

    private ChatUserDTO mapToDTO(ChatUser chatUser) {
        ChatUserDTO dto = new ChatUserDTO();
        dto.setId(chatUser.getId());
        dto.setChatId(chatUser.getChat().getId());
        dto.setUserId(chatUser.getUser().getId());
        dto.setUserName(chatUser.getUser().getName());
        dto.setCreatedAt(chatUser.getCreatedAt());
        dto.setUpdatedAt(chatUser.getUpdatedAt());
        return dto;
    }
}