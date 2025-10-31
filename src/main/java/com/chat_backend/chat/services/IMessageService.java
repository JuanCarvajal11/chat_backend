package com.chat_backend.chat.services;

import com.chat_backend.chat.dtos.request.CreateMessageDTO;
import com.chat_backend.chat.dtos.response.MessageDTO;
import com.chat_backend.chat.entities.Chat;
import com.chat_backend.chat.entities.Message;
import com.chat_backend.chat.entities.User;

import java.util.List;
import java.util.Optional;

public interface IMessageService {
    MessageDTO sendMessage(CreateMessageDTO dto);

    MessageDTO sendMessage(Message message, User sender);

    Optional<MessageDTO> getMessageById(Long id);

    List<MessageDTO> getMessagesByChatId(Long chatId);

    List<MessageDTO> getMessagesByChat(Chat chat);

    List<MessageDTO> getMessagesByUserId(Long userId);

    List<MessageDTO> getMessagesByUser(User user);
}
