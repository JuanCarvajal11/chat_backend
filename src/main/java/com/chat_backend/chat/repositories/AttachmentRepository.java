package com.chat_backend.chat.repositories;

import com.chat_backend.chat.entities.Attachment;
import com.chat_backend.chat.entities.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AttachmentRepository extends JpaRepository<Attachment, Long> {
    List<Attachment> findByMessage(Message message);
}
