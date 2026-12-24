package com.careerpilot.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class UpdateProfileRequestDto {

    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 50)
    private String name;

    public UpdateProfileRequestDto() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
