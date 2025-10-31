package com.chat_backend.chat.services;

import com.chat_backend.chat.dtos.request.CreateChatDTO;
import com.chat_backend.chat.dtos.response.ChatDTO;
import com.chat_backend.chat.entities.Chat;
import com.chat_backend.chat.entities.User;
import java.util.List;
import java.util.Optional;

public interface IChatService {
    ChatDTO createChat(CreateChatDTO dto);
    Optional<ChatDTO> getChatById(Long id);
    List<ChatDTO> getChatsByUserId(Long userId);
}
