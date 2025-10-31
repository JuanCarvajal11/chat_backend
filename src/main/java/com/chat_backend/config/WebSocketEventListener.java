package com.chat_backend.config;

import com.chat_backend.chat.services.impl.PresenceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;
import org.springframework.web.socket.messaging.SessionSubscribeEvent;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@RequiredArgsConstructor
@Slf4j
public class WebSocketEventListener {

    private final PresenceService presenceService;

    // Mapear sessionId -> userId
    private final Map<String, Long> sessionUserMap = new ConcurrentHashMap<>();

    @EventListener
    public void handleWebSocketConnectListener(SessionConnectedEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        log.info("🔌 Nueva conexión WebSocket. SessionId: {}", headerAccessor.getSessionId());
    }

    @EventListener
    public void handleSubscribeEvent(SessionSubscribeEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());

        // Extraer userId del destino de suscripción
        String destination = headerAccessor.getDestination();
        log.info("📡 Suscripción: SessionId={}, Destination={}",
                headerAccessor.getSessionId(), destination);
    }

    @EventListener
    public void handleWebSocketDisconnectListener(SessionDisconnectEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        String sessionId = headerAccessor.getSessionId();

        log.info("🔌 Desconexión WebSocket. SessionId: {}", sessionId);

        // Buscar userId asociado a esta sesión
        Long userId = sessionUserMap.remove(sessionId);

        if (userId != null) {
            presenceService.userDisconnected(userId);
            log.info("❌ Usuario {} desconectado (sesión {})", userId, sessionId);
        } else {
            log.warn("⚠️ Desconexión de sesión sin userId: {}", sessionId);
        }
    }

    /**
     * Metodo publico para registrar la asociación sessionId -> userId
     */
    public void registerUserSession(String sessionId, Long userId) {
        sessionUserMap.put(sessionId, userId);
        log.info("🔗 Sesión registrada: {} -> Usuario {}", sessionId, userId);
    }
}