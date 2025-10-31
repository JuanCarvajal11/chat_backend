package com.chat_backend.chat.dtos.response;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ChatDTO {
    private Long id;
    private String type;
    private String name;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private List<ChatUserDTO> users;
}
