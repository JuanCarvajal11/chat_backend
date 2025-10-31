package com.chat_backend.chat.services;

import com.chat_backend.chat.dtos.request.AddUserToChatDTO;
import com.chat_backend.chat.dtos.response.ChatUserDTO;
import com.chat_backend.chat.entities.ChatUser;
import com.chat_backend.chat.entities.Chat;
import com.chat_backend.chat.entities.User;
import java.util.List;
import java.util.Optional;

public interface IChatUserService {
    ChatUserDTO addUserToChat(AddUserToChatDTO addUserToChatDTO);

    void removeUserFromChat(Long chatId, Long userId);

    List<ChatUserDTO> getUsersByChatId(Long chatId);

    List<ChatUserDTO> getChatsByUserId(Long userId);

    Optional<ChatUserDTO> getByChatAndUser(Long chatId, Long userId);
}
