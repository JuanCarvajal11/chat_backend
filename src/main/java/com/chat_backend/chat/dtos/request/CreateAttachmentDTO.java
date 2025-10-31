package com.chat_backend.chat.dtos.request;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Data
public class CreateAttachmentDTO {
    @NotNull(message = "El messageId es obligatorio")
    private Long messageId;

    @NotBlank(message = "El nombre del archivo es obligatorio")
    private String fileName;

    @NotBlank(message = "El tipo de archivo es obligatorio")
    private String fileType; // image, pdf, excel

    @NotNull(message = "El tamaño del archivo es obligatorio")
    private Long fileSize;

    @NotBlank(message = "La URL del archivo es obligatoria")
    private String fileUrl;
}
