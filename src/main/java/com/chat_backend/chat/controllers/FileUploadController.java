package com.chat_backend.chat.controllers;

import com.chat_backend.chat.dtos.response.FileUpload;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Validated
@Slf4j
public class FileUploadController {

    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024; // 10MB
    private static final List<String> ALLOWED_EXTENSIONS = Arrays.asList(
            ".jpg", ".jpeg", ".png", ".gif", ".pdf", ".doc", ".docx", ".xls", ".xlsx"
    );

    @Value("${file.upload-dir:uploads}")
    private String uploadDir;

    @Value("${server.port:8080}")
    private String serverPort;

    @Value("${server.host:localhost}")
    private String serverHost;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<FileUpload> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam @Min(1) Long chatId,
            @RequestParam @Min(1) Long senderId
    ) {
        try {
            // Validar archivo vacio
            if (file.isEmpty()) {
                log.warn("Intento de subir archivo vacio");
                return ResponseEntity.badRequest().build();
            }

            // Validar tamaño
            if (file.getSize() > MAX_FILE_SIZE) {
                log.warn("Archivo excede el tamaño maximo: {} bytes", file.getSize());
                return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE).build();
            }

            // Validar extension
            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null || !isValidExtension(originalFilename)) {
                log.warn("Extension de archivo no permitida: {}", originalFilename);
                return ResponseEntity.badRequest().build();
            }

            // Crear directorio si no existe
            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
                log.info("Directorio de uploads creado: {}", uploadDir);
            }

            // Generar nombre unico
            String fileExtension = getFileExtension(originalFilename);
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String uniqueFileName = String.format("chat_%d_%s_%s%s",
                    chatId, timestamp, UUID.randomUUID().toString().substring(0, 8), fileExtension);

            // Guardar archivo
            Path filePath = uploadPath.resolve(uniqueFileName);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            log.info("Archivo guardado: {} (tamaño: {} bytes)", uniqueFileName, file.getSize());

            // Construir URL
            String fileUrl = String.format("http://%s:%s/api/files/download/%s",
                    serverHost, serverPort, uniqueFileName);

            // Crear thumbnail para imagenes
            String thumbnailUrl = null;
            if (isImageFile(file.getContentType())) {
                thumbnailUrl = fileUrl; // Implementar generacion de thumbnails si es necesario
            }

            // Preparar respuesta
            FileUpload response = FileUpload.builder()
                    .fileName(originalFilename)
                    .storedFileName(uniqueFileName)
                    .fileUrl(fileUrl)
                    .thumbnailUrl(thumbnailUrl)
                    .fileType(file.getContentType())
                    .fileSize(file.getSize())
                    .chatId(chatId)
                    .senderId(senderId)
                    .uploadedAt(LocalDateTime.now())
                    .build();

            return ResponseEntity.ok(response);

        } catch (IOException e) {
            log.error("Error al subir archivo: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/download/{fileName}")
    public ResponseEntity<Resource> downloadFile(@PathVariable String fileName) {
        try {
            // Validar nombre de archivo (prevenir path traversal)
            if (fileName.contains("..") || fileName.contains("/") || fileName.contains("\\")) {
                log.warn("Intento de path traversal detectado: {}", fileName);
                return ResponseEntity.badRequest().build();
            }

            Path filePath = Paths.get(uploadDir).resolve(fileName).normalize();
            Resource resource = new UrlResource(filePath.toUri());

            if (!resource.exists() || !resource.isReadable()) {
                log.warn("Archivo no encontrado o no legible: {}", fileName);
                return ResponseEntity.notFound().build();
            }

            // Determinar tipo de contenido
            String contentType = Files.probeContentType(filePath);
            if (contentType == null) {
                contentType = MediaType.APPLICATION_OCTET_STREAM_VALUE;
            }

            log.debug("Descargando archivo: {}", fileName);

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "inline; filename=\"" + resource.getFilename() + "\"")
                    .body(resource);

        } catch (MalformedURLException e) {
            log.error("URL malformada para archivo: {}", fileName, e);
            return ResponseEntity.badRequest().build();
        } catch (IOException e) {
            log.error("Error al leer archivo: {}", fileName, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // Metodos auxiliares
    private boolean isValidExtension(String filename) {
        String extension = getFileExtension(filename).toLowerCase();
        return ALLOWED_EXTENSIONS.contains(extension);
    }

    private String getFileExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf("."));
    }

    private boolean isImageFile(String contentType) {
        return contentType != null && contentType.startsWith("image/");
    }
}