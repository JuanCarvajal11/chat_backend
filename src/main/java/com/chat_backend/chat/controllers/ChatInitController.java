package com.chat_backend.chat.controllers;

import com.chat_backend.chat.dtos.response.ChatInitDataDTO;
import com.chat_backend.chat.dtos.response.MessageDTO;
import com.chat_backend.chat.services.IChatInitService;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Validated
@Slf4j
public class ChatInitController {

    private final IChatInitService chatInitService;

    /**
     * Inicializar chat para un usuario
     * GET /api/chat/init/{userId}
     */
    @GetMapping("/init/{userId}")
    public ResponseEntity<ChatInitDataDTO> initializeChat(@PathVariable @Min(1) Long userId) {
        log.info("Inicializando chat para usuario: {}", userId);
        ChatInitDataDTO initData = chatInitService.initializeChat(userId);
        return ResponseEntity.ok(initData);
    }

    /**
     * Obtener mensajes de un chat con paginacion
     * GET /api/chat/{chatId}/messages?userId=1&page=0&size=50
     */
    @GetMapping("/{chatId}/messages")
    public ResponseEntity<Page<MessageDTO>> getChatMessages(
            @PathVariable @Min(1) Long chatId,
            @RequestParam @Min(1) Long userId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "50") @Min(1) @Max(100) int size
    ) {
        log.debug("Obteniendo mensajes del chat {} para usuario {}, pagina: {}, tamaño: {}",
                chatId, userId, page, size);

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<MessageDTO> messages = chatInitService.getChatMessages(chatId, userId, pageable);

        return ResponseEntity.ok(messages);
    }
}