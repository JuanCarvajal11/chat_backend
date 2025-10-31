package com.chat_backend.chat.services;

import com.chat_backend.chat.dtos.request.CreateAttachmentDTO;
import com.chat_backend.chat.dtos.response.AttachmentDTO;

import java.util.List;
import java.util.Optional;

public interface IAttachmentService {
    AttachmentDTO addAttachment(CreateAttachmentDTO dto);
    List<AttachmentDTO> getAttachmentsByMessageId(Long messageId);
    Optional<AttachmentDTO> getAttachmentById(Long id);
}
