package com.chat_backend.chat.repositories;

import com.chat_backend.chat.entities.MessageRead;
import com.chat_backend.chat.entities.Message;
import com.chat_backend.chat.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface MessageReadRepository extends JpaRepository<MessageRead, Long> {
    Optional<MessageRead> findByMessageAndUser(Message message, User user);
    List<MessageRead> findByMessage(Message message);
    List<MessageRead> findByUser(User user);
}
