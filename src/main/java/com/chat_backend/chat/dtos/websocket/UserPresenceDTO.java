package com.chat_backend.chat.dtos.websocket;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserPresenceDTO {
    private Long userId;
    private String userName; // NUEVO: Nombre del usuario
    private String status; // NUEVO: "online", "offline", "away"
}