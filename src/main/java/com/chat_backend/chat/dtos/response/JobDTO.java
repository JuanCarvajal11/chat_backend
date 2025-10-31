package com.chat_backend.chat.dtos.response;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class JobDTO {
    private Long id;
    private String queue;
    private String payload;
    private Integer attempts;
    private LocalDateTime reservedAt;
    private LocalDateTime availableAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
