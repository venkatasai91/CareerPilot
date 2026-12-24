
package com.careerpilot.career.controller;

import java.util.List;

import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.careerpilot.career.dto.ResumeResponseDto;
import com.careerpilot.career.entity.Resume;
import com.careerpilot.career.security.AuthenticatedUserPrincipal;
import com.careerpilot.career.service.ResumeService;

@RestController
@RequestMapping("/api/resumes")
public class ResumeController {

    private final ResumeService resumeService;

    public ResumeController(ResumeService resumeService) {
        this.resumeService = resumeService;
    }

    // Upload resume
    @PostMapping(value = "/upload",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ResumeResponseDto> uploadResume(
            @RequestParam("file") MultipartFile file,
            Authentication authentication) {

        AuthenticatedUserPrincipal principal =
                (AuthenticatedUserPrincipal) authentication.getPrincipal();

        Resume resume = resumeService.uploadResume(file, principal.getId());

        ResumeResponseDto response = new ResumeResponseDto(
                resume.getId(),
                resume.getFileName(),
                resume.getUploadedAt()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Get my resumes
    @GetMapping("/my-resumes")
    public ResponseEntity<List<ResumeResponseDto>> getMyResumes(
            Authentication authentication) {

        AuthenticatedUserPrincipal principal =
                (AuthenticatedUserPrincipal) authentication.getPrincipal();

        List<ResumeResponseDto> responses =
                resumeService.getMyResumes(principal.getId())
                        .stream()
                        .map(resume -> new ResumeResponseDto(
                                resume.getId(),
                                resume.getFileName(),
                                resume.getUploadedAt()
                        ))
                        .toList();

        return ResponseEntity.ok(responses);
    }

    // Download resume
    @GetMapping("/{resumeId}/download")
    public ResponseEntity<Resource> downloadResume(
            @PathVariable Long resumeId,
            Authentication authentication) {

        AuthenticatedUserPrincipal principal =
                (AuthenticatedUserPrincipal) authentication.getPrincipal();

        Resource resource = resumeService.downloadResume(
                resumeId, principal.getId());

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }

    // Delete resume
    @DeleteMapping("/{resumeId}")
    public ResponseEntity<Void> deleteResume(
            @PathVariable Long resumeId,
            Authentication authentication) {

        AuthenticatedUserPrincipal principal =
                (AuthenticatedUserPrincipal) authentication.getPrincipal();

        resumeService.deleteResume(resumeId, principal.getId());

        return ResponseEntity.noContent().build();
    }
}
