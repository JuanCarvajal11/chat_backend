package com.chat_backend.chat.dtos.websocket;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileMessageDTO {
    private Long messageId;
    private Long chatId;
    private Long senderId;
    private String senderName; // Nombre del remitente
    private String fileName;
    private String fileType; // image/png, application/pdf, etc.
    private Long fileSize; // en bytes
    private String fileUrl; // URL donde se guardo el archivo
    private String thumbnailUrl; // para imagenes
    private String status; // sent, delivered, read
    private LocalDateTime createdAt;
}