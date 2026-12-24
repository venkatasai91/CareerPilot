
package com.careerpilot.career.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.careerpilot.career.dto.ApplicationRequestDto;
import com.careerpilot.career.dto.ApplicationResponseDto;
import com.careerpilot.career.dto.ApplicationStatusRequestDto;
import com.careerpilot.career.security.AuthenticatedUserPrincipal;
import com.careerpilot.career.service.ApplicationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {

    private final ApplicationService applicationService;

    public ApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    // 1. Apply for a job
    @PostMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ApplicationResponseDto> applyForJob(
            @Valid @RequestBody ApplicationRequestDto dto,
            Authentication authentication) {

        AuthenticatedUserPrincipal principal =
                (AuthenticatedUserPrincipal) authentication.getPrincipal();

        ApplicationResponseDto response =
                applicationService.applyForJob(dto, principal.getId());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // 2. Get my applications
    @GetMapping("/my-applications")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<ApplicationResponseDto>> getMyApplications(
            Authentication authentication) {

        AuthenticatedUserPrincipal principal =
                (AuthenticatedUserPrincipal) authentication.getPrincipal();

        List<ApplicationResponseDto> applications =
                applicationService.getMyApplications(principal.getId());

        return ResponseEntity.ok(applications);
    }

    // 3. Get application by ID
    @GetMapping("/{applicationId}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ApplicationResponseDto> getApplicationById(
            @PathVariable Long applicationId,
            Authentication authentication) {

        AuthenticatedUserPrincipal principal =
                (AuthenticatedUserPrincipal) authentication.getPrincipal();

        ApplicationResponseDto response =
                applicationService.getApplicationById(
                        applicationId, principal.getId());

        return ResponseEntity.ok(response);
    }

    // 4. Withdraw application
    @PatchMapping("/{applicationId}/withdraw")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ApplicationResponseDto> withdrawApplication(
            @PathVariable Long applicationId,
            Authentication authentication) {

        AuthenticatedUserPrincipal principal =
                (AuthenticatedUserPrincipal) authentication.getPrincipal();

        ApplicationResponseDto response =
                applicationService.withdrawApplication(
                        applicationId, principal.getId());

        return ResponseEntity.ok(response);
    }

    // 5. Admin updates application status
    @PatchMapping("/{applicationId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApplicationResponseDto> updateApplicationStatus(
            @PathVariable Long applicationId,
            @Valid @RequestBody ApplicationStatusRequestDto dto) {

        ApplicationResponseDto response =
                applicationService.updateApplicationStatus(
                        applicationId, dto.getStatus());

        return ResponseEntity.ok(response);
    }
}
