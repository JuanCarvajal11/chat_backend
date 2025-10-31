package com.chat_backend.chat.dtos.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Data
public class CreateUserDTO {
    @NotBlank(message = "El nombre es obligatorio")
    private String name;

    @Email(message = "El email debe ser válido")
    @NotBlank(message = "El email es obligatorio")
    private String email;

    @NotNull(message = "El ID del sistema principal es obligatorio")
    private Long mainSystemId;

}
