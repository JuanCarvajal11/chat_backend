package com.chat_backend.chat.dtos.request;

import lombok.Data;
import jakarta.validation.constraints.NotNull;

@Data
public class CreateNotificationDTO {
    @NotNull
    private Long userId;

    @NotNull
    private String type;

    private String title;

    private String message;

    private Long relatedId;

    private String data;
}