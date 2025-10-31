package com.chat_backend.chat.services.impl;

import com.chat_backend.chat.dtos.request.CreateUserDTO;
import com.chat_backend.chat.dtos.response.UserDTO;
import com.chat_backend.chat.entities.User;
import com.chat_backend.chat.repositories.UserRepository;
import com.chat_backend.chat.services.IUserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService implements IUserService {

    private final UserRepository userRepository;

    @Override
    @Transactional
    public UserDTO createUser(CreateUserDTO dto) {
        log.info("Creando usuario: {}", dto.getEmail());

        // Validaciones
        validateUserCreation(dto);

        // Verificar duplicados
        if (userRepository.findByEmail(dto.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email ya registrado: " + dto.getEmail());
        }

        if (dto.getMainSystemId() != null &&
                userRepository.findByMainSystemId(dto.getMainSystemId()).isPresent()) {
            throw new IllegalArgumentException("mainSystemId ya registrado: " + dto.getMainSystemId());
        }

        // Crear usuario
        User user = new User();
        user.setName(dto.getName());
        user.setEmail(dto.getEmail());
        user.setMainSystemId(dto.getMainSystemId());
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());

        User saved = userRepository.save(user);
        log.info("Usuario {} creado con ID: {}", saved.getEmail(), saved.getId());

        return mapToDTO(saved);
    }

    @Override
    public Optional<UserDTO> getUserById(Long id) {
        log.debug("Obteniendo usuario por ID: {}", id);
        return userRepository.findById(id).map(this::mapToDTO);
    }

    @Override
    public Optional<UserDTO> getUserByEmail(String email) {
        log.debug("Obteniendo usuario por email: {}", email);
        return userRepository.findByEmail(email).map(this::mapToDTO);
    }

    // ========== METODOS PRIVADOS ==========

    private void validateUserCreation(CreateUserDTO dto) {
        if (dto.getEmail() == null || dto.getEmail().isBlank()) {
            throw new IllegalArgumentException("Email obligatorio");
        }

        if (dto.getName() == null || dto.getName().isBlank()) {
            throw new IllegalArgumentException("Nombre obligatorio");
        }

        if (dto.getMainSystemId() == null) {
            throw new IllegalArgumentException("mainSystemId obligatorio");
        }
    }

    private UserDTO mapToDTO(User user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setName(user.getName());
        dto.setEmail(user.getEmail());
        dto.setMainSystemId(user.getMainSystemId());
        dto.setCreatedAt(user.getCreatedAt());
        dto.setUpdatedAt(user.getUpdatedAt());
        return dto;
    }
}