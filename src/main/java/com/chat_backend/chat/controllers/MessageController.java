package com.chat_backend.chat.controllers;

import com.chat_backend.chat.dtos.request.CreateMessageDTO;
import com.chat_backend.chat.dtos.response.MessageDTO;
import com.chat_backend.chat.services.IMessageService;
import com.chat_backend.chat.services.IMessageReadService;
import com.chat_backend.chat.services.IMessageDeletionService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Validated
@Slf4j
public class MessageController {

    private final IMessageService messageService;
    private final IMessageReadService messageReadService;
    private final IMessageDeletionService messageDeletionService;

    @PostMapping
    public ResponseEntity<MessageDTO> sendMessage(@RequestBody @Valid CreateMessageDTO dto) {
        log.info("Enviando mensaje del usuario {} al chat {}", dto.getUserId(), dto.getChatId());
        MessageDTO sent = messageService.sendMessage(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(sent);
    }

    @GetMapping("/chat/{chatId}")
    public ResponseEntity<List<MessageDTO>> getMessagesByChat(@PathVariable @Min(1) Long chatId) {
        log.debug("Obteniendo mensajes del chat: {}", chatId);
        List<MessageDTO> messages = messageService.getMessagesByChatId(chatId);
        return ResponseEntity.ok(messages);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MessageDTO> getMessageById(@PathVariable @Min(1) Long id) {
        log.debug("Obteniendo mensaje: {}", id);
        return messageService.getMessageById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<MessageDTO>> getMessagesByUser(@PathVariable @Min(1) Long userId) {
        log.debug("Obteniendo mensajes del usuario: {}", userId);
        List<MessageDTO> messages = messageService.getMessagesByUserId(userId);
        return ResponseEntity.ok(messages);
    }

    @PostMapping("/{messageId}/read")
    public ResponseEntity<Void> markAsRead(
            @PathVariable @Min(1) Long messageId,
            @RequestParam @Min(1) Long userId
    ) {
        log.info("Usuario {} marco como leido el mensaje {}", userId, messageId);
        messageReadService.markAsRead(messageId, userId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{messageId}/delete")
    public ResponseEntity<Void> deleteMessageForUser(
            @PathVariable @Min(1) Long messageId,
            @RequestParam @Min(1) Long userId
    ) {
        log.info("Usuario {} elimino el mensaje {}", userId, messageId);
        messageDeletionService.deleteMessageForUser(messageId, userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/user/{userId}/deleted")
    public ResponseEntity<List<Long>> getDeletedMessagesByUser(@PathVariable @Min(1) Long userId) {
        log.debug("Obteniendo mensajes eliminados del usuario: {}", userId);
        List<Long> deletedMessageIds = messageDeletionService.getDeletedMessageIdsByUserId(userId);
        return ResponseEntity.ok(deletedMessageIds);
    }
}