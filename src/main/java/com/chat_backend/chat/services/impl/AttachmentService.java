package com.chat_backend.chat.services.impl;

import com.chat_backend.chat.dtos.request.CreateAttachmentDTO;
import com.chat_backend.chat.dtos.response.AttachmentDTO;
import com.chat_backend.chat.entities.Attachment;
import com.chat_backend.chat.entities.Message;
import com.chat_backend.chat.exception.ResourceNotFoundException;
import com.chat_backend.chat.repositories.AttachmentRepository;
import com.chat_backend.chat.repositories.MessageRepository;
import com.chat_backend.chat.services.IAttachmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AttachmentService implements IAttachmentService {

    private static final List<String> ALLOWED_FILE_TYPES = Arrays.asList("image", "pdf", "excel", "document");
    private static final long MAX_FILE_SIZE = 10_000_000L; // 10MB

    private final AttachmentRepository attachmentRepository;
    private final MessageRepository messageRepository;

    @Override
    @Transactional
    public AttachmentDTO addAttachment(CreateAttachmentDTO dto) {
        log.info("Agregando attachment al mensaje: {}", dto.getMessageId());

        // Validar mensaje
        Message message = messageRepository.findById(dto.getMessageId())
                .orElseThrow(() -> new ResourceNotFoundException("Mensaje no encontrado: " + dto.getMessageId()));

        // Validar tipo de archivo
        validateFileType(dto.getFileType());

        // Validar tamaño
        validateFileSize(dto.getFileSize());

        // Crear attachment
        Attachment attachment = new Attachment();
        attachment.setMessage(message);
        attachment.setFileName(dto.getFileName());
        attachment.setFileType(dto.getFileType());
        attachment.setFileSize(dto.getFileSize());
        attachment.setFileUrl(dto.getFileUrl());
        attachment.setCreatedAt(LocalDateTime.now());

        Attachment saved = attachmentRepository.save(attachment);
        log.info("Attachment {} creado para mensaje {}", saved.getId(), message.getId());

        return mapToDTO(saved);
    }

    @Override
    public List<AttachmentDTO> getAttachmentsByMessageId(Long messageId) {
        log.debug("Obteniendo attachments del mensaje: {}", messageId);

        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new ResourceNotFoundException("Mensaje no encontrado: " + messageId));

        return attachmentRepository.findByMessage(message).stream()
                .map(this::mapToDTO)
                .toList();
    }

    @Override
    public Optional<AttachmentDTO> getAttachmentById(Long id) {
        log.debug("Obteniendo attachment: {}", id);
        return attachmentRepository.findById(id).map(this::mapToDTO);
    }

    // ========== METODOS PRIVADOS ==========

    private void validateFileType(String fileType) {
        if (fileType == null || !ALLOWED_FILE_TYPES.contains(fileType.toLowerCase())) {
            throw new IllegalArgumentException(
                    "Tipo de archivo no permitido: " + fileType + ". Permitidos: " + ALLOWED_FILE_TYPES);
        }
    }

    private void validateFileSize(Long fileSize) {
        if (fileSize == null || fileSize <= 0) {
            throw new IllegalArgumentException("Tamaño de archivo invalido");
        }

        if (fileSize > MAX_FILE_SIZE) {
            throw new IllegalArgumentException(
                    "Archivo demasiado grande: " + fileSize + " bytes. Maximo: " + MAX_FILE_SIZE + " bytes");
        }
    }

    private AttachmentDTO mapToDTO(Attachment attachment) {
        AttachmentDTO dto = new AttachmentDTO();
        dto.setId(attachment.getId());
        dto.setMessageId(attachment.getMessage().getId());
        dto.setFileName(attachment.getFileName());
        dto.setFileType(attachment.getFileType());
        dto.setFileSize(attachment.getFileSize());
        dto.setFileUrl(attachment.getFileUrl());
        dto.setCreatedAt(attachment.getCreatedAt());
        return dto;
    }
}