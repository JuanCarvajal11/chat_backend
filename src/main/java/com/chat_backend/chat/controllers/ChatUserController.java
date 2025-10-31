package com.chat_backend.chat.controllers;

import com.chat_backend.chat.dtos.request.AddUserToChatDTO;
import com.chat_backend.chat.dtos.response.ChatUserDTO;
import com.chat_backend.chat.services.IChatUserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chat-users")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Validated
@Slf4j
public class ChatUserController {

    private final IChatUserService chatUserService;

    @PostMapping
    public ResponseEntity<ChatUserDTO> addUserToChat(@RequestBody @Valid AddUserToChatDTO dto) {
        log.info("Agregando usuario {} al chat {}", dto.getUserId(), dto.getChatId());
        ChatUserDTO added = chatUserService.addUserToChat(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(added);
    }

    @DeleteMapping
    public ResponseEntity<Void> removeUserFromChat(
            @RequestParam @Min(1) Long chatId,
            @RequestParam @Min(1) Long userId
    ) {
        log.info("Removiendo usuario {} del chat {}", userId, chatId);
        chatUserService.removeUserFromChat(chatId, userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/chat/{chatId}")
    public ResponseEntity<List<ChatUserDTO>> getUsersByChat(@PathVariable @Min(1) Long chatId) {
        log.debug("Obteniendo usuarios del chat: {}", chatId);
        List<ChatUserDTO> users = chatUserService.getUsersByChatId(chatId);
        return ResponseEntity.ok(users);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ChatUserDTO>> getChatsByUser(@PathVariable @Min(1) Long userId) {
        log.debug("Obteniendo chats del usuario: {}", userId);
        List<ChatUserDTO> chats = chatUserService.getChatsByUserId(userId);
        return ResponseEntity.ok(chats);
    }

    @GetMapping
    public ResponseEntity<ChatUserDTO> getByChatAndUser(
            @RequestParam @Min(1) Long chatId,
            @RequestParam @Min(1) Long userId
    ) {
        log.debug("Buscando relacion chat {} - usuario {}", chatId, userId);
        return chatUserService.getByChatAndUser(chatId, userId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}