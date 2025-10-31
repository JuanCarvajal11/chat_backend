package com.chat_backend.chat.services.impl;

import com.chat_backend.chat.dtos.request.CreateChatDTO;
import com.chat_backend.chat.dtos.response.ChatDTO;
import com.chat_backend.chat.dtos.response.ChatUserDTO;
import com.chat_backend.chat.entities.Chat;
import com.chat_backend.chat.entities.ChatUser;
import com.chat_backend.chat.entities.User;
import com.chat_backend.chat.exception.ResourceNotFoundException;
import com.chat_backend.chat.repositories.ChatRepository;
import com.chat_backend.chat.repositories.ChatUserRepository;
import com.chat_backend.chat.repositories.UserRepository;
import com.chat_backend.chat.services.IChatService;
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
public class ChatService implements IChatService {

    private final ChatRepository chatRepository;
    private final ChatUserRepository chatUserRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public ChatDTO createChat(CreateChatDTO dto) {
        log.info("Creando chat de tipo: {}", dto.getType());

        // Validaciones
        validateChatCreation(dto);

        // Crear chat
        Chat chat = new Chat();
        chat.setType(dto.getType());
        chat.setName(determineChatName(dto));
        chat.setCreatedAt(LocalDateTime.now());
        chat.setUpdatedAt(LocalDateTime.now());

        Chat savedChat = chatRepository.save(chat);
        log.info("Chat {} creado exitosamente", savedChat.getId());

        // Obtener usuarios
        List<User> users = dto.getUserIds().stream()
                .map(this::getUserOrThrow)
                .toList();

        // Crear relaciones ChatUser
        users.forEach(user -> createChatUser(savedChat, user));

        return mapToDTO(savedChat, users);
    }

    @Override
    public Optional<ChatDTO> getChatById(Long id) {
        log.debug("Obteniendo chat: {}", id);

        return chatRepository.findById(id)
                .map(chat -> {
                    List<User> users = chatUserRepository.findByChat(chat).stream()
                            .map(ChatUser::getUser)
                            .toList();
                    return mapToDTO(chat, users);
                });
    }

    @Override
    public List<ChatDTO> getChatsByUserId(Long userId) {
        log.debug("Obteniendo chats del usuario: {}", userId);

        User user = getUserOrThrow(userId);

        return chatUserRepository.findByUser(user).stream()
                .map(cu -> {
                    Chat chat = cu.getChat();
                    List<User> users = chatUserRepository.findByChat(chat).stream()
                            .map(ChatUser::getUser)
                            .toList();
                    return mapToDTO(chat, users);
                })
                .toList();
    }

    // ========== METODOS PRIVADOS ==========

    private void validateChatCreation(CreateChatDTO dto) {
        if (dto.getType() == null || dto.getType().isBlank()) {
            throw new IllegalArgumentException("Tipo de chat obligatorio");
        }

        if (dto.getUserIds() == null || dto.getUserIds().isEmpty()) {
            throw new IllegalArgumentException("Debe haber al menos un usuario");
        }

        String chatType = dto.getType().toLowerCase();

        if ("group".equals(chatType)) {
            if (dto.getName() == null || dto.getName().isBlank()) {
                throw new IllegalArgumentException("Nombre obligatorio para grupo");
            }
            if (dto.getUserIds().size() < 2) {
                throw new IllegalArgumentException("Un grupo debe tener al menos 2 usuarios");
            }
        } else if ("individual".equals(chatType) && dto.getUserIds().size() != 2) {
                throw new IllegalArgumentException("Un chat individual debe tener exactamente 2 usuarios");
            }

    }

    private String determineChatName(CreateChatDTO dto) {
        if ("individual".equalsIgnoreCase(dto.getType()) && dto.getUserIds().size() >= 2) {
            User secondUser = getUserOrThrow(dto.getUserIds().get(1));
            return secondUser.getName();
        }
        return dto.getName();
    }

    private void createChatUser(Chat chat, User user) {
        ChatUser chatUser = new ChatUser();
        chatUser.setChat(chat);
        chatUser.setUser(user);
        chatUser.setCreatedAt(LocalDateTime.now());
        chatUser.setUpdatedAt(LocalDateTime.now());
        chatUserRepository.save(chatUser);
    }

    private User getUserOrThrow(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + userId));
    }

    private ChatDTO mapToDTO(Chat chat, List<User> users) {
        ChatDTO dto = new ChatDTO();
        dto.setId(chat.getId());
        dto.setType(chat.getType());
        dto.setName(chat.getName());
        dto.setCreatedAt(chat.getCreatedAt());
        dto.setUpdatedAt(chat.getUpdatedAt());

        dto.setUsers(users.stream().map(u -> {
            ChatUserDTO cuDto = new ChatUserDTO();
            cuDto.setUserId(u.getId());
            cuDto.setUserName(u.getName());
            return cuDto;
        }).toList());

        return dto;
    }
}