package com.chat_backend.chat.dtos.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileUpload {
    private String fileName;
    private String storedFileName;
    private String fileUrl;
    private String thumbnailUrl;
    private String fileType;
    private Long fileSize;
    private Long chatId;
    private Long senderId;
    private LocalDateTime uploadedAt;
}