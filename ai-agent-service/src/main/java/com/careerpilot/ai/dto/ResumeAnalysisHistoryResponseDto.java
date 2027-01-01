
package com.careerpilot.ai.dto;

import java.time.LocalDateTime;

public class ResumeAnalysisHistoryResponseDto {

    private Long id;

    private String fileName;

    private LocalDateTime createdAt;

    public ResumeAnalysisHistoryResponseDto(
            Long id,
            String fileName,
            LocalDateTime createdAt) {

        this.id = id;
        this.fileName = fileName;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getFileName() {
        return fileName;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
