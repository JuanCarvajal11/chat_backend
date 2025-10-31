package com.chat_backend.chat.services.impl;

import com.chat_backend.chat.dtos.request.CreateJobDTO;
import com.chat_backend.chat.dtos.response.JobDTO;
import com.chat_backend.chat.entities.Job;
import com.chat_backend.chat.repositories.JobRepository;
import com.chat_backend.chat.services.IJobService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class JobService implements IJobService {

    private final JobRepository jobRepository;

    @Override
    @Transactional
    public JobDTO createJob(CreateJobDTO dto) {
        log.info("Creando job en cola: {}", dto.getQueue());

        // Validaciones
        validateJobCreation(dto);

        // Crear job
        Job job = new Job();
        job.setQueue(dto.getQueue());
        job.setPayload(dto.getPayload());
        job.setAttempts(0);
        job.setCreatedAt(LocalDateTime.now());
        job.setAvailableAt(LocalDateTime.now());
        job.setReservedAt(null);

        Job saved = jobRepository.save(job);
        log.info("Job {} creado en cola {}", saved.getId(), saved.getQueue());

        return mapToDTO(saved);
    }

    @Override
    public List<JobDTO> getJobsByQueue(String queue) {
        log.debug("Obteniendo jobs de la cola: {}", queue);

        if (queue == null || queue.isBlank()) {
            throw new IllegalArgumentException("Queue es obligatorio");
        }

        return jobRepository.findByQueue(queue).stream()
                .map(this::mapToDTO)
                .toList();
    }

    @Override
    public Optional<JobDTO> getJobById(Long id) {
        log.debug("Obteniendo job: {}", id);
        return jobRepository.findById(id).map(this::mapToDTO);
    }

    // ========== METODOS PRIVADOS ==========

    private void validateJobCreation(CreateJobDTO dto) {
        if (dto.getQueue() == null || dto.getQueue().isBlank()) {
            throw new IllegalArgumentException("Queue obligatorio");
        }

        if (dto.getPayload() == null || dto.getPayload().isBlank()) {
            throw new IllegalArgumentException("Payload obligatorio");
        }
    }

    private JobDTO mapToDTO(Job job) {
        JobDTO dto = new JobDTO();
        dto.setId(job.getId());
        dto.setQueue(job.getQueue());
        dto.setPayload(job.getPayload());
        dto.setAttempts(job.getAttempts());
        dto.setReservedAt(job.getReservedAt());
        dto.setAvailableAt(job.getAvailableAt());
        dto.setCreatedAt(job.getCreatedAt());
        return dto;
    }
}