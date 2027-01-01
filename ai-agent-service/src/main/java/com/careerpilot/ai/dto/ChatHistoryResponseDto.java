package com.careerpilot.ai.dto;

import java.util.List;

public class ChatHistoryResponseDto {

    private String conversationId;
    private List<ChatMessageResponseDto> messages;

    public ChatHistoryResponseDto(
            String conversationId,
            List<ChatMessageResponseDto> messages) {
        this.conversationId = conversationId;
        this.messages = messages;
    }

    public String getConversationId() {
        return conversationId;
    }

    public List<ChatMessageResponseDto> getMessages() {
        return messages;
    }
}