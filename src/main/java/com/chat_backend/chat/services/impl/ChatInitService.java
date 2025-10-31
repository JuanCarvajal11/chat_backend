package com.chat_backend.chat.services.impl;

import com.chat_backend.chat.dtos.response.*;
import com.chat_backend.chat.entities.*;
import com.chat_backend.chat.repositories.*;
import com.chat_backend.chat.services.IChatInitService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChatInitService implements IChatInitService {

    private final UserRepository userRepository;
    private final ChatUserRepository chatUserRepository;
    private final MessageRepository messageRepository;
    private final MessageReadRepository messageReadRepository;
    private final NotificationRepository notificationRepository;
    private final PresenceService presenceService;

    @Override
    @Transactional(readOnly = true)
    public ChatInitDataDTO initializeChat(Long userId) {
        // Buscar usuario
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado: " + userId));

        ChatInitDataDTO initData = new ChatInitDataDTO();

        // 1. Datos del usuario actual
        initData.setCurrentUser(mapToUserSummary(user));

        // 2. Chats con resumen
        List<ChatSummaryDTO> chats = getUserChatsInternal(userId);
        initData.setChats(chats);

        // 3. Notificaciones no leídas
        List<NotificationDTO> unreadNotifications = getUnreadNotificationsInternal(userId);
        initData.setUnreadNotifications(unreadNotifications);

        // 4. Total de mensajes no leídos
        int totalUnread = chats.stream()
                .mapToInt(ChatSummaryDTO::getUnreadCount)
                .sum();
        initData.setTotalUnreadMessages(totalUnread);

        log.info("Chat inicializado para usuario {}: {} chats, {} notificaciones, {} mensajes sin leer",
                userId, chats.size(), unreadNotifications.size(), totalUnread);

        return initData;
    }

    @Override
    @Transactional(readOnly = true)
    public ChatSummariesDTO getUserChatSummaries(Long userId) {
        List<ChatSummaryDTO> chats = getUserChatsInternal(userId);

        ChatSummariesDTO result = new ChatSummariesDTO();
        result.setChats(chats);
        result.setTotalChats(chats.size());

        int totalUnread = chats.stream()
                .mapToInt(ChatSummaryDTO::getUnreadCount)
                .sum();
        result.setTotalUnreadMessages(totalUnread);

        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MessageDTO> getChatMessages(Long chatId, Long userId, Pageable pageable) {
        // Verificar que el usuario pertenece al chat
        Chat chat = new Chat();
        chat.setId(chatId);
        User user = new User();
        user.setId(userId);

        boolean belongs = chatUserRepository.findByChatAndUser(chat, user).isPresent();
        if (!belongs) {
            throw new IllegalArgumentException("Usuario no pertenece al chat");
        }

        // Obtener todos los mensajes del chat
        List<Message> allMessages = messageRepository.findByChat(chat);

        // Ordenar por fecha descendente
        allMessages.sort(Comparator.comparing(Message::getCreatedAt).reversed());

        // Aplicar paginación manualmente
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), allMessages.size());

        List<Message> pageContent = allMessages.subList(start, end);

        // Convertir a DTOs
        List<MessageDTO> messageDTOs = pageContent.stream()
                .map(this::mapToMessageDTO)
                .collect(Collectors.toList());

        return new PageImpl<>(messageDTOs, pageable, allMessages.size());
    }

    @Override
    @Transactional(readOnly = true)
    public NotificationsDTO getNotifications(Long userId, boolean includeRead) {
        User user = new User();
        user.setId(userId);

        List<Notification> notifications;
        if (includeRead) {
            List<Notification> readNotifications = notificationRepository.findByUserAndReadOrderByCreatedAtDesc(user, true);
            List<Notification> unreadNotifications = notificationRepository.findByUserAndReadOrderByCreatedAtDesc(user, false);

            notifications = new ArrayList<>();
            notifications.addAll(unreadNotifications);
            notifications.addAll(readNotifications);
        } else {
            notifications = notificationRepository.findByUserAndReadOrderByCreatedAtDesc(user, false);
        }

        List<NotificationDTO> notificationDTOs = notifications.stream()
                .map(this::mapToNotificationDTO)
                .collect(Collectors.toList());

        NotificationsDTO result = new NotificationsDTO();
        result.setNotifications(notificationDTOs);
        result.setUnreadCount((int) notifications.stream().filter(n -> !n.getRead()).count());

        return result;
    }

    @Override
    @Transactional
    public void markNotificationAsRead(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new IllegalArgumentException("Notificación no encontrada"));

        notification.setRead(true);
        notificationRepository.save(notification);

        log.info("Notificación {} marcada como leída", notificationId);
    }

    @Override
    @Transactional
    public void markAllNotificationsAsRead(Long userId) {
        User user = new User();
        user.setId(userId);

        List<Notification> unreadNotifications = notificationRepository.findByUserAndReadOrderByCreatedAtDesc(user, false);

        unreadNotifications.forEach(n -> n.setRead(true));
        notificationRepository.saveAll(unreadNotifications);

        log.info("Marcadas {} notificaciones como leídas para usuario {}", unreadNotifications.size(), userId);
    }

    // ========== MÉTODOS PRIVADOS ==========

    /**
     * Obtener todos los chats del usuario con información resumida
     */
    private List<ChatSummaryDTO> getUserChatsInternal(Long userId) {
        User user = new User();
        user.setId(userId);

        List<ChatUser> chatUsers = chatUserRepository.findByUser(user);

        return chatUsers.stream()
                .map(cu -> {
                    Chat chat = cu.getChat();
                    ChatSummaryDTO summary = new ChatSummaryDTO();

                    summary.setChatId(chat.getId());
                    summary.setChatName(getChatName(chat, userId));
                    summary.setChatType(getChatType(chat));
                    summary.setParticipants(getChatParticipants(chat, userId));
                    summary.setLastMessage(getLastMessage(chat));
                    summary.setUnreadCount(getUnreadCount(chat.getId(), userId));
                    summary.setLastActivity(getLastActivity(chat));

                    return summary;
                })
                .sorted(Comparator.comparing(ChatSummaryDTO::getLastActivity,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .collect(Collectors.toList());
    }

    /**
     * Obtener notificaciones no leídas del usuario
     */
    private List<NotificationDTO> getUnreadNotificationsInternal(Long userId) {
        User user = new User();
        user.setId(userId);

        List<Notification> notifications = notificationRepository.findByUserAndReadOrderByCreatedAtDesc(user, false);

        return notifications.stream()
                .map(this::mapToNotificationDTO)
                .collect(Collectors.toList());
    }

    /**
     * Obtener nombre del chat
     * Si es grupal, usar el nombre del chat
     * Si es individual, usar el nombre del otro usuario
     */
    private String getChatName(Chat chat, Long currentUserId) {
        // Si el chat tiene nombre propio (grupal), usarlo
        if (chat.getName() != null && !chat.getName().isBlank()) {
            return chat.getName();
        }

        // Si es chat individual, usar nombre del otro usuario
        List<ChatUser> participants = chatUserRepository.findByChat(chat);
        if (participants.size() == 2) {
            User otherUser = participants.stream()
                    .map(ChatUser::getUser)
                    .filter(u -> !u.getId().equals(currentUserId))
                    .findFirst()
                    .orElse(null);

            if (otherUser != null) {
                return otherUser.getName();
            }
        }

        // Fallback para chats grupales sin nombre
        return "Chat #" + chat.getId();
    }

    /**
     * Determinar tipo de chat (individual o grupal)
     */
    private String getChatType(Chat chat) {
        int participantCount = chatUserRepository.findByChat(chat).size();
        return participantCount <= 2 ? "individual" : "group";
    }

    /**
     * Obtener participantes del chat (excluyendo al usuario actual)
     */
    private List<UserSummaryDTO> getChatParticipants(Chat chat, Long excludeUserId) {
        return chatUserRepository.findByChat(chat).stream()
                .map(ChatUser::getUser)
                .filter(u -> !u.getId().equals(excludeUserId))
                .limit(5) // Limitar a 5 para no sobrecargar
                .map(this::mapToUserSummary)
                .collect(Collectors.toList());
    }

    /**
     * Obtener último mensaje del chat
     */
    private MessageDTO getLastMessage(Chat chat) {
        return messageRepository.findTopByChatOrderByCreatedAtDesc(chat)
                .map(this::mapToMessageDTO)
                .orElse(null);
    }

    /**
     * Contar mensajes sin leer en un chat para un usuario
     */
    private Integer getUnreadCount(Long chatId, Long userId) {
        Chat chat = new Chat();
        chat.setId(chatId);
        User user = new User();
        user.setId(userId);

        List<Message> messages = messageRepository.findByChat(chat);

        // Contar solo mensajes de otros usuarios que no han sido leídos
        return (int) messages.stream()
                .filter(m -> !m.getUser().getId().equals(userId)) // No contar propios mensajes
                .filter(m -> !isMessageRead(m.getId(), userId)) // No leídos
                .count();
    }

    /**
     * Verificar si un mensaje fue leído por el usuario
     */
    private boolean isMessageRead(Long messageId, Long userId) {
        Message message = new Message();
        message.setId(messageId);
        User user = new User();
        user.setId(userId);

        return messageReadRepository.findByMessageAndUser(message, user).isPresent();
    }

    /**
     * Obtener la fecha de la última actividad del chat
     */
    private LocalDateTime getLastActivity(Chat chat) {
        return messageRepository.findTopByChatOrderByCreatedAtDesc(chat)
                .map(Message::getCreatedAt)
                .orElse(chat.getCreatedAt());
    }

    // ========== MAPPERS ==========

    /**
     * Mapear entidad User a UserSummaryDTO
     */
    private UserSummaryDTO mapToUserSummary(User user) {
        UserSummaryDTO dto = new UserSummaryDTO();
        dto.setId(user.getId());
        dto.setName(user.getName());
        dto.setEmail(user.getEmail());
        dto.setStatus(presenceService.isUserOnline(user.getId()) ? "online" : "offline");
        dto.setLastSeenAt(user.getLastSeenAt());
        return dto;
    }

    /**
     * Mapear entidad Message a MessageDTO
     */
    private MessageDTO mapToMessageDTO(Message message) {
        MessageDTO dto = new MessageDTO();
        dto.setId(message.getId());
        dto.setChatId(message.getChat().getId());
        dto.setSenderId(message.getUser().getId());
        dto.setContent(message.getContent());
        dto.setStatus(message.getStatus());
        dto.setCreatedAt(message.getCreatedAt());
        dto.setUpdatedAt(message.getUpdatedAt());
        dto.setDeletedAt(message.getDeletedAt());

        // Mapear attachments
        if (message.getAttachments() != null && !message.getAttachments().isEmpty()) {
            dto.setAttachmentIds(message.getAttachments().stream()
                    .map(Attachment::getId)
                    .collect(Collectors.toList()));
        }

        // Mapear replyTo
        if (message.getReplyTo() != null) {
            dto.setReplyToId(message.getReplyTo().getId());
        }

        return dto;
    }

    /**
     * Mapear entidad Notification a NotificationDTO
     */
    private NotificationDTO mapToNotificationDTO(Notification notification) {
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