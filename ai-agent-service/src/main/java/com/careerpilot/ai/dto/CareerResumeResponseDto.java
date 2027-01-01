package com.careerpilot.ai.dto;

import java.time.LocalDateTime;

public class CareerResumeResponseDto {

    private Long id;
    private String fileName;
    private LocalDateTime uploadedAt;

    public CareerResumeResponseDto() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }

    public void setUploadedAt(LocalDateTime uploadedAt) {
        this.uploadedAt = uploadedAt;
    }
}