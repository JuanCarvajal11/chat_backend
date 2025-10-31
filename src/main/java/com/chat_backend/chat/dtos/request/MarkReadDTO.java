package com.chat_backend.chat.dtos.request;

import lombok.Data;
import jakarta.validation.constraints.NotNull;

@Data
public class MarkReadDTO {
    @NotNull(message = "El messageId es obligatorio")
    private Long messageId;

    @NotNull(message = "El userId es obligatorio")
    private Long userId;
}
