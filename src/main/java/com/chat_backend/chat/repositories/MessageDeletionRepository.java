package com.chat_backend.chat.repositories;

import com.chat_backend.chat.entities.MessageDeletion;
import com.chat_backend.chat.entities.Message;
import com.chat_backend.chat.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface MessageDeletionRepository extends JpaRepository<MessageDeletion, Long> {
    Optional<MessageDeletion> findByMessageAndUser(Message message, User user);
    List<MessageDeletion> findByMessage(Message message);
    List<MessageDeletion> findByUser(User user);
}
