package com.chat_backend.chat.repositories;

import com.chat_backend.chat.entities.Chat;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ChatRepository extends JpaRepository<Chat, Long> {
    List<Chat> findByType(String type);
}
