package com.chat_backend.chat.dtos.request;

import com.chat_backend.chat.entities.Chat;
import com.chat_backend.chat.entities.Message;
import com.chat_backend.chat.entities.User;
import lombok.Data;

@Data
public class CreateMessageDTO {
    private Long chatId;
    private Long userId;
    private String content;
    private Long replyToId;

    public Message toEntity(Chat chat, User user) {
        Message message = new Message();
        message.setChat(chat);
        message.setUser(user);
        message.setContent(this.content);
        if (this.replyToId != null) {
            Message reply = new Message();
            reply.setId(this.replyToId);
            message.setReplyTo(reply);
        }
        return message;
    }
}
