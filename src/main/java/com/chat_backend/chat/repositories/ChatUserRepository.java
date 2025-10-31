package com.chat_backend.chat.repositories;

import com.chat_backend.chat.entities.ChatUser;
import com.chat_backend.chat.entities.Chat;
import com.chat_backend.chat.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ChatUserRepository extends JpaRepository<ChatUser, Long> {
    Optional<ChatUser> findByChatAndUser(Chat chat, User user);
    List<ChatUser> findByChat(Chat chat);
    List<ChatUser> findByUser(User user);
    List<ChatUser> findByChatId(Long chatId); // AGREGAR ESTE
}