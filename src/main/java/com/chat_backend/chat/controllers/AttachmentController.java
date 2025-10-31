package com.chat_backend.chat.controllers;

import com.chat_backend.chat.dtos.request.CreateAttachmentDTO;
import com.chat_backend.chat.dtos.response.AttachmentDTO;
import com.chat_backend.chat.services.IAttachmentService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/attachments")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Validated
@Slf4j
public class AttachmentController {

    private final IAttachmentService attachmentService;

    @PostMapping
    public ResponseEntity<AttachmentDTO> addAttachment(@RequestBody @Valid CreateAttachmentDTO dto) {
        log.info("Agregando attachment al mensaje: {}", dto.getMessageId());
        AttachmentDTO added = attachmentService.addAttachment(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(added);
    }

    @GetMapping("/message/{messageId}")
    public ResponseEntity<List<AttachmentDTO>> getAttachmentsByMessage(
            @PathVariable @Min(1) Long messageId
    ) {
        log.debug("Obteniendo attachments del mensaje: {}", messageId);
        List<AttachmentDTO> attachments = attachmentService.getAttachmentsByMessageId(messageId);
        return ResponseEntity.ok(attachments);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AttachmentDTO> getAttachmentById(@PathVariable @Min(1) Long id) {
        log.debug("Obteniendo attachment: {}", id);
        return attachmentService.getAttachmentById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}