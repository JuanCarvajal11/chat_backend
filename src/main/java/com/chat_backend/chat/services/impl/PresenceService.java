package com.chat_backend.chat.services.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Slf4j
public class PresenceService {

    private final Set<Long> onlineUsers = ConcurrentHashMap.newKeySet();

    /**
     * Marcar usuario como conectado
     */
    public void userConnected(Long userId) {
        if (userId != null) {
            onlineUsers.add(userId);
            log.info("Usuario {} conectado. Total online: {}", userId, onlineUsers.size());
        }
    }

    /**
     * Marcar usuario como desconectado
     */
    public void userDisconnected(Long userId) {
        if (userId != null) {
            onlineUsers.remove(userId);
            log.info("Usuario {} desconectado. Total online: {}", userId, onlineUsers.size());
        }
    }

    /**
     * Verificar si un usuario esta online
     */
    public boolean isUserOnline(Long userId) {
        return userId != null && onlineUsers.contains(userId);
    }

    /**
     * Obtener todos los usuarios online
     */
    public Set<Long> getOnlineUsers() {
        return Set.copyOf(onlineUsers);
    }

    /**
     * Obtener cantidad de usuarios online
     */
    public int getOnlineUsersCount() {
        return onlineUsers.size();
    }

    /**
     * Limpiar todos los usuarios (util para testing)
     */
    public void clearAll() {
        int count = onlineUsers.size();
        onlineUsers.clear();
        log.info("Limpiados {} usuarios de presencia", count);
    }
}