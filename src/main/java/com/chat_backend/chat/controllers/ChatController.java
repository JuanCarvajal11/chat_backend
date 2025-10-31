package com.chat_backend.chat.controllers;

import com.chat_backend.chat.dtos.request.CreateChatDTO;
import com.chat_backend.chat.dtos.response.ChatDTO;
import com.chat_backend.chat.services.IChatService;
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
@RequestMapping("/api/chats")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Validated
@Slf4j
public class ChatController {

    private final IChatService chatService;

    @PostMapping
    public ResponseEntity<ChatDTO> createChat(@RequestBody @Valid CreateChatDTO dto) {
        log.info("Creando nuevo chat de tipo: {}", dto.getType());
        ChatDTO chat = chatService.createChat(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(chat);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ChatDTO> getChatById(@PathVariable @Min(1) Long id) {
        log.debug("Obteniendo chat: {}", id);
        return chatService.getChatById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ChatDTO>> getChatsByUser(@PathVariable @Min(1) Long userId) {
        log.debug("Obteniendo chats del usuario: {}", userId);
        List<ChatDTO> chats = chatService.getChatsByUserId(userId);
        return ResponseEntity.ok(chats);
    }
}