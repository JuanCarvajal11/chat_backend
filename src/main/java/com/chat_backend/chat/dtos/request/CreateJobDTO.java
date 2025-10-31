package com.chat_backend.chat.dtos.request;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;

@Data
public class CreateJobDTO {
    @NotBlank(message = "El nombre de la cola es obligatorio")
    private String queue;

    @NotBlank(message = "El payload es obligatorio")
    private String payload;
}
