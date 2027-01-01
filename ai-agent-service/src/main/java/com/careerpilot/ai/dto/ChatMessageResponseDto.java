package com.careerpilot.ai.dto;

public class ChatMessageResponseDto {

    private String role;
    private String content;

    public ChatMessageResponseDto(String role, String content) {
        this.role = role;
        this.content = content;
    }

    public String getRole() {
        return role;
    }

    public String getContent() {
        return content;
    }
}