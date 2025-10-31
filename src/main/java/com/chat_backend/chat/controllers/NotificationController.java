package com.chat_backend.chat.controllers;

import com.chat_backend.chat.dtos.request.CreateNotificationDTO;
import com.chat_backend.chat.dtos.response.NotificationDTO;
import com.chat_backend.chat.services.INotificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Validated
@Slf4j
public class NotificationController {

    private final INotificationService notificationService;

    @PostMapping
    public ResponseEntity<NotificationDTO> sendNotification(@RequestBody @Valid CreateNotificationDTO dto) {
        log.info("Enviando notificacion al usuario {}", dto.getUserId());
        NotificationDTO saved = notificationService.sendNotification(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }
}