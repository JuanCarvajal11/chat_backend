package com.chat_backend.chat.services;

import com.chat_backend.chat.dtos.response.MessageDeletionDTO;
import com.chat_backend.chat.entities.Message;
import com.chat_backend.chat.entities.User;
import java.util.List;
import java.util.Optional;

public interface IMessageDeletionService {

    void deleteMessageForUser(Long messageId, Long userId);
    MessageDeletionDTO deleteMessageForUser(Message message, User user);
    List<Long> getDeletedMessageIdsByUserId(Long userId);
    List<MessageDeletionDTO> getDeletionsByMessage(Message message);
    List<MessageDeletionDTO> getDeletionsByUser(User user);
    Optional<MessageDeletionDTO> getDeletionByMessageAndUser(Message message, User user);
}