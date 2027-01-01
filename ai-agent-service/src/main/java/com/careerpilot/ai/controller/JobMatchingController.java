
package com.careerpilot.ai.controller;

import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.careerpilot.ai.dto.CareerResumeResponseDto;
import com.careerpilot.ai.service.JobMatchingService;
import com.careerpilot.ai.service.ResumeSelectionService;

@RestController
@RequestMapping("/api/ai/job-matching")
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class JobMatchingController {

    private final JobMatchingService jobMatchingService;
    private final ResumeSelectionService resumeSelectionService;

    public JobMatchingController(
            JobMatchingService jobMatchingService,
            ResumeSelectionService resumeSelectionService) {

        this.jobMatchingService = jobMatchingService;
        this.resumeSelectionService = resumeSelectionService;
    }

    // Get all resumes uploaded by the authenticated user
    @GetMapping("/resumes")
    public ResponseEntity<List<CareerResumeResponseDto>> getMyResumes(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String token) {

        List<CareerResumeResponseDto> resumes =
                resumeSelectionService.getMyResumes(token);

        return ResponseEntity.ok(resumes);
    }

    // Match a selected resume against all available jobs
    @PostMapping("/{resumeId}")
    public ResponseEntity<String> matchJobs(
            @PathVariable Long resumeId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String token) {

        String result = jobMatchingService.matchJobs(resumeId, token);

        return ResponseEntity.ok(result);
    }
}
