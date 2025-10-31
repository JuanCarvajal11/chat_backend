package com.chat_backend.chat.services;

import com.chat_backend.chat.dtos.response.MessageReadDTO;
import com.chat_backend.chat.entities.Message;
import com.chat_backend.chat.entities.User;
import java.util.List;
import java.util.Optional;

public interface IMessageReadService {
    void markAsRead(Long messageId, Long userId);
    MessageReadDTO markAsRead(Message message, User user);
    List<MessageReadDTO> getReadsByMessage(Message message);
    List<MessageReadDTO> getReadsByUser(User user);
    Optional<MessageReadDTO> getReadByMessageAndUser(Message message, User user);
}