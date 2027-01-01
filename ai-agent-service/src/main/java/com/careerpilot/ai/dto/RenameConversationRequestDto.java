package com.careerpilot.ai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RenameConversationRequestDto {

    @NotBlank(message = "Title cannot be empty")
    @Size(max = 200, message = "Title must not exceed 200 characters")
    private String title;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }
}