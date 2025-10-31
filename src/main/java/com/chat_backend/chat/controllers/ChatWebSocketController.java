package com.chat_backend.chat.controllers;

import com.chat_backend.config.WebSocketEventListener;
import com.chat_backend.chat.dtos.websocket.*;
import com.chat_backend.chat.entities.Chat;
import com.chat_backend.chat.entities.Message;
import com.chat_backend.chat.entities.User;
import com.chat_backend.chat.services.IMessageService;
import com.chat_backend.chat.services.IMessageReadService;
import com.chat_backend.chat.services.impl.PresenceService;
import com.chat_backend.chat.repositories.ChatRepository;
import com.chat_backend.chat.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Controller;

import java.time.LocalDateTime;

@Controller
@RequiredArgsConstructor
@Slf4j
public class ChatWebSocketController {

    private final IMessageService messageService;
    private final IMessageReadService messageReadService;
    private final SimpMessagingTemplate messagingTemplate;
    private final ChatRepository chatRepository;
    private final UserRepository userRepository;
    private final PresenceService presenceService;
    private final WebSocketEventListener webSocketEventListener;

    @MessageMapping("/user/connect")
    public void userConnect(@Payload UserPresenceDTO presenceDTO, StompHeaderAccessor headerAccessor) {
        String sessionId = headerAccessor.getSessionId();
        Long userId = presenceDTO.getUserId();

        log.info("Usuario {} conectado. SessionId: {}", userId, sessionId);

        presenceService.userConnected(userId);
        webSocketEventListener.registerUserSession(sessionId, userId);
    }

    @MessageMapping("/user/disconnect")
    public void userDisconnect(@Payload UserPresenceDTO presenceDTO) {
        log.info("Usuario {} desconectado manualmente", presenceDTO.getUserId());
        presenceService.userDisconnected(presenceDTO.getUserId());
    }

    @MessageMapping("/chat/{chatId}/sendMessage")
    public void sendMessage(
            @DestinationVariable Long chatId,
            @Payload ChatMessageDTO chatMessageDTO
    ) {
        try {
            log.debug("Recibido mensaje para chat {}: {}", chatId, chatMessageDTO.getContent());

            Chat chat = chatRepository.findById(chatId)
                    .orElseThrow(() -> new IllegalArgumentException("Chat no encontrado: " + chatId));

            User sender = userRepository.findById(chatMessageDTO.getSenderId())
                    .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado: " + chatMessageDTO.getSenderId()));

            Message message = new Message();
            message.setChat(chat);
            message.setUser(sender);
            message.setContent(chatMessageDTO.getContent());
            message.setStatus("sent");
            message.setCreatedAt(LocalDateTime.now());

            var savedMessage = messageService.sendMessage(message, sender);

            chat.setUpdatedAt(LocalDateTime.now());
            chatRepository.save(chat);
            messagingTemplate.convertAndSend("/topic/chats/update", chat.getId());


            // 🔹 Enviar el mensaje por el socket
            ChatMessageDTO responseDTO = ChatMessageDTO.builder()
                    .id(savedMessage.getId())
                    .chatId(savedMessage.getChatId())
                    .senderId(savedMessage.getSenderId())
                    .senderName(sender.getName())
                    .content(savedMessage.getContent())
                    .status(savedMessage.getStatus())
                    .createdAt(savedMessage.getCreatedAt())
                    .build();

            messagingTemplate.convertAndSend("/topic/chat/" + chatId, responseDTO);

            // 🔹 Notificar a los clientes que el chat se actualizó (opcional)
            messagingTemplate.convertAndSend("/topic/chats/update", chat.getId());

            // 🔹 Actualizar estado del mensaje a "delivered"
            updateMessageStatus(chatId, savedMessage.getId(), "delivered");

            log.info("Mensaje {} enviado al chat {}", savedMessage.getId(), chatId);

        } catch (Exception e) {
            log.error("Error al enviar mensaje: {}", e.getMessage(), e);
            sendErrorToUser(chatMessageDTO.getSenderId(), "Error al enviar mensaje: " + e.getMessage());
        }
    }


    @MessageMapping("/chat/{chatId}/typing")
    public void userTyping(
            @DestinationVariable Long chatId,
            @Payload TypingIndicatorDTO typingDTO
    ) {
        typingDTO.setChatId(chatId);
        typingDTO.setTimestamp(LocalDateTime.now());

        log.trace("Usuario {} escribiendo en chat {}", typingDTO.getUserId(), chatId);

        messagingTemplate.convertAndSend("/topic/chat/" + chatId + "/typing", typingDTO);
    }

    @MessageMapping("/chat/{chatId}/read")
    public void markMessageAsRead(
            @DestinationVariable Long chatId,
            @Payload MessageStatusDTO statusDTO
    ) {
        try {
            Message message = new Message();
            message.setId(statusDTO.getMessageId());

            User user = new User();
            user.setId(statusDTO.getUserId());

            messageReadService.markAsRead(message, user);

            statusDTO.setStatus("read");
            statusDTO.setTimestamp(LocalDateTime.now());

            messagingTemplate.convertAndSend("/topic/chat/" + chatId + "/status", statusDTO);

            log.debug("Mensaje {} marcado como leido por usuario {}",
                    statusDTO.getMessageId(), statusDTO.getUserId());

        } catch (Exception e) {
            log.error("Error al marcar mensaje como leido: {}", e.getMessage(), e);
            sendErrorToUser(statusDTO.getUserId(), "Error al marcar como leido: " + e.getMessage());
        }
    }

    @MessageMapping("/chat/{chatId}/sendFile")
    public void sendFile(
            @DestinationVariable Long chatId,
            @Payload FileMessageDTO fileMessageDTO
    ) {
        try {
            Chat chat = chatRepository.findById(chatId)
                    .orElseThrow(() -> new IllegalArgumentException("Chat no encontrado: " + chatId));

            User sender = userRepository.findById(fileMessageDTO.getSenderId())
                    .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

            Message message = new Message();
            message.setChat(chat);
            message.setUser(sender);
            message.setContent("[ARCHIVO] " + fileMessageDTO.getFileName());
            message.setStatus("sent");
            message.setCreatedAt(LocalDateTime.now());

            var savedMessage = messageService.sendMessage(message, sender);

            fileMessageDTO.setMessageId(savedMessage.getId());
            fileMessageDTO.setStatus("sent");
            fileMessageDTO.setCreatedAt(savedMessage.getCreatedAt());

            messagingTemplate.convertAndSend("/topic/chat/" + chatId, fileMessageDTO);

            log.info("Archivo {} enviado al chat {}", fileMessageDTO.getFileName(), chatId);

        } catch (Exception e) {
            log.error("Error al enviar archivo: {}", e.getMessage(), e);
            sendErrorToUser(fileMessageDTO.getSenderId(), "Error al enviar archivo: " + e.getMessage());
        }
    }

    private void updateMessageStatus(Long chatId, Long messageId, String newStatus) {
        MessageStatusDTO statusDTO = new MessageStatusDTO();
        statusDTO.setMessageId(messageId);
        statusDTO.setStatus(newStatus);
        statusDTO.setTimestamp(LocalDateTime.now());

        messagingTemplate.convertAndSend("/topic/chat/" + chatId + "/status", statusDTO);
    }

    private void sendErrorToUser(Long userId, String errorMessage) {
        ChatMessageDTO errorDTO = new ChatMessageDTO();
        errorDTO.setContent(errorMessage);
        errorDTO.setStatus("error");

        messagingTemplate.convertAndSendToUser(
                userId.toString(),
                "/queue/errors",
                errorDTO
        );
    }
}