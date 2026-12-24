
package com.careerpilot.career.dto;

import com.careerpilot.career.enums.ApplicationStatus;

import jakarta.validation.constraints.NotNull;

public class ApplicationStatusRequestDto {

    @NotNull(message = "Application status is required")
    private ApplicationStatus status;

    public ApplicationStatusRequestDto() {

    }

    public ApplicationStatus getStatus() {
        return status;
    }

    public void setStatus(ApplicationStatus status) {
        this.status = status;
    }
}
