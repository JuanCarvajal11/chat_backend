package com.chat_backend.chat.dtos.request;

import lombok.Data;
import jakarta.validation.constraints.NotNull;

@Data
public class AddUserToChatDTO {
    @NotNull(message = "El chatId es obligatorio")
    private Long chatId;

    @NotNull(message = "El userId es obligatorio")
    private Long userId;
}
