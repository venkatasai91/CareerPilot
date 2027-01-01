package com.careerpilot.ai.dto;

import jakarta.validation.constraints.NotBlank;

public class ChatRequestDto {
	
	@NotBlank(message = "Conversation ID cannot be empty")
	private String conversationId;

    @NotBlank(message = "Message cannot be empty")
    private String message;

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
    
    public String getConversationId() {
        return conversationId;
    }

    public void setConversationId(String conversationId) {
        this.conversationId = conversationId;
    }
}