package com.chat_backend.chat.services;

import com.chat_backend.chat.dtos.request.CreateNotificationDTO;
import com.chat_backend.chat.dtos.response.NotificationDTO;
import com.chat_backend.chat.entities.Message;
import com.chat_backend.chat.entities.Notification;
import com.chat_backend.chat.entities.User;
import java.util.List;
import java.util.Optional;

public interface INotificationService {
    NotificationDTO sendNotification(CreateNotificationDTO dto);

}
