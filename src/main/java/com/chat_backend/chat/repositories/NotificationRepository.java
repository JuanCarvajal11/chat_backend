package com.chat_backend.chat.repositories;

import com.chat_backend.chat.entities.Notification;
import com.chat_backend.chat.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByUser(User user);
    List<Notification> findByUserAndReadOrderByCreatedAtDesc(User user, Boolean read);
    int countByUserIdAndRead(Long userId, Boolean read);
}