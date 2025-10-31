package com.chat_backend.chat.services;

import com.chat_backend.chat.dtos.request.CreateJobDTO;
import com.chat_backend.chat.dtos.response.JobDTO;
import com.chat_backend.chat.entities.Job;
import java.util.List;
import java.util.Optional;

public interface IJobService {
    JobDTO createJob(CreateJobDTO dto);
    List<JobDTO> getJobsByQueue(String queue);
    Optional<JobDTO> getJobById(Long id);
}
