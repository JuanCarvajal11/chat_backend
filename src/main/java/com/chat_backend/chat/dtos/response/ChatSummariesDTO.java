package com.chat_backend.chat.dtos.response;

import lombok.Data;
import java.util.List;

@Data
public class ChatSummariesDTO {
    private List<ChatSummaryDTO> chats;
    private Integer totalChats;
    private Integer totalUnreadMessages;
}