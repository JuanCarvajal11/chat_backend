package com.chat_backend.chat.controllers;

import com.chat_backend.chat.dtos.request.CreateJobDTO;
import com.chat_backend.chat.dtos.response.JobDTO;
import com.chat_backend.chat.services.IJobService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Validated
@Slf4j
public class JobController {

    private final IJobService jobService;

    @PostMapping
    public ResponseEntity<JobDTO> createJob(@RequestBody @Valid CreateJobDTO dto) {
        log.info("Creando job en cola: {}", dto.getQueue());
        JobDTO job = jobService.createJob(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(job);
    }

    @GetMapping("/{id}")
    public ResponseEntity<JobDTO> getJobById(@PathVariable @Min(1) Long id) {
        log.debug("Obteniendo job: {}", id);
        return jobService.getJobById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/queue/{queue}")
    public ResponseEntity<List<JobDTO>> getJobsByQueue(@PathVariable @NotBlank String queue) {
        log.debug("Obteniendo jobs de la cola: {}", queue);
        List<JobDTO> jobs = jobService.getJobsByQueue(queue);
        return ResponseEntity.ok(jobs);
    }
}