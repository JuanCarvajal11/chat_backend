package com.chat_backend.chat.repositories;

import com.chat_backend.chat.entities.Message;
import com.chat_backend.chat.entities.Chat;
import com.chat_backend.chat.entities.User;
import org.hibernate.query.Page;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Optional;

public interface MessageRepository extends JpaRepository<Message, Long> {
    List<Message> findByChat(Chat chat);
    List<Message> findByUser(User user);
    Optional<Message> findTopByChatOrderByCreatedAtDesc(Chat chat);
}
