package com.chat_backend.chat.services;

import com.chat_backend.chat.dtos.response.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IChatInitService {
    ChatInitDataDTO initializeChat(Long userId);
    ChatSummariesDTO getUserChatSummaries(Long userId);
    Page<MessageDTO> getChatMessages(Long chatId, Long userId, Pageable pageable);
    NotificationsDTO getNotifications(Long userId, boolean includeRead);
    void markNotificationAsRead(Long notificationId);
    void markAllNotificationsAsRead(Long userId);
}