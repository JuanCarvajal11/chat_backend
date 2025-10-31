package com.chat_backend.chat.repositories;

import com.chat_backend.chat.entities.Job;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface JobRepository extends JpaRepository<Job, Long> {
    List<Job> findByQueue(String queue);
}
