package com.chat_backend.chat.dtos.request;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

@Data
public class CreateChatDTO {
    @NotBlank(message = "El tipo de chat es obligatorio")
    private String type; // individual o group

    private String name; // obligatorio si es group

    @NotEmpty(message = "Debe haber al menos un usuario")
    private List<Long> userIds;
}
