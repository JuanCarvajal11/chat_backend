package com.chat_backend.chat.services;

import com.chat_backend.chat.dtos.request.CreateUserDTO;
import com.chat_backend.chat.dtos.response.UserDTO;
import com.chat_backend.chat.entities.User;
import java.util.Optional;

public interface IUserService {
    UserDTO createUser(CreateUserDTO dto);
    Optional<UserDTO> getUserById(Long id);
    Optional<UserDTO> getUserByEmail(String email);
}
