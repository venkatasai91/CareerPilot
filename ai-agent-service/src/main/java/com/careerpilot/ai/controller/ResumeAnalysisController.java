
package com.careerpilot.ai.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.careerpilot.ai.dto.ResumeAnalysisHistoryResponseDto;
import com.careerpilot.ai.dto.ResumeAnalysisResponseDto;
import com.careerpilot.ai.security.AuthenticatedUserPrincipal;
import com.careerpilot.ai.service.ResumeAnalysisService;
import com.careerpilot.ai.service.ResumeTextExtractionService;

@RestController
@RequestMapping("/api/ai/resume")
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class ResumeAnalysisController {

    private final ResumeTextExtractionService extractionService;
    private final ResumeAnalysisService analysisService;

    public ResumeAnalysisController(
            ResumeTextExtractionService extractionService,
            ResumeAnalysisService analysisService) {

        this.extractionService = extractionService;
        this.analysisService = analysisService;
    }

    // Analyze and save resume

    @PostMapping(
            value = "/analyze",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ResumeAnalysisResponseDto> analyzeResume(
            @RequestParam("file") MultipartFile file) {

        String resumeText = extractionService.extractText(file);

        Long userId = getAuthenticatedUserId();

        String fileName = file.getOriginalFilename();

        ResumeAnalysisResponseDto response =
                analysisService.analyzeResume(
                        resumeText, fileName, userId);

        return ResponseEntity.ok(response);
    }

    // Get all resume analysis history

    @GetMapping("/history")
    public ResponseEntity<List<ResumeAnalysisHistoryResponseDto>>
            getMyResumeAnalyses() {

        Long userId = getAuthenticatedUserId();

        return ResponseEntity.ok(
                analysisService.getMyResumeAnalyses(userId));
    }

    // Get one resume analysis

    @GetMapping("/history/{id}")
    public ResponseEntity<ResumeAnalysisResponseDto> getResumeAnalysis(
            @PathVariable Long id) {

        Long userId = getAuthenticatedUserId();

        return ResponseEntity.ok(
                analysisService.getResumeAnalysis(id, userId));
    }

    // Delete one resume analysis

    @DeleteMapping("/history/{id}")
    public ResponseEntity<Void> deleteResumeAnalysis(
            @PathVariable Long id) {

        Long userId = getAuthenticatedUserId();

        analysisService.deleteResumeAnalysis(id, userId);

        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    // Get authenticated user ID

    private Long getAuthenticatedUserId() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        AuthenticatedUserPrincipal principal =
                (AuthenticatedUserPrincipal) authentication.getPrincipal();

        return principal.getId();
    }
}
