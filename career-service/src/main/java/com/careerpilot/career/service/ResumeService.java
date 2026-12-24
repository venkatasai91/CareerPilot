
package com.careerpilot.career.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.careerpilot.career.entity.Resume;
import com.careerpilot.career.exception.ResumeNotFoundException;
import com.careerpilot.career.repository.ResumeRepository;

@Service
public class ResumeService {

    private final ResumeRepository resumeRepository;

    @Value("${app.file.upload-dir}")
    private String uploadDir;

    public ResumeService(ResumeRepository resumeRepository) {
        this.resumeRepository = resumeRepository;
    }

    // Upload resume
    public Resume uploadResume(MultipartFile file, Long userId) {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please select a file");
        }

        String originalFileName = file.getOriginalFilename();

        if (originalFileName == null ||
                !originalFileName.toLowerCase().endsWith(".pdf") ||
                !"application/pdf".equalsIgnoreCase(file.getContentType())) {
            throw new IllegalArgumentException("Only PDF files are allowed");
        }

        String fileName = UUID.randomUUID() + ".pdf";

        Path uploadPath = Paths.get(uploadDir)
                .toAbsolutePath()
                .normalize();

        try {
            Files.createDirectories(uploadPath);

            Path filePath = uploadPath.resolve(fileName).normalize();

            if (!filePath.startsWith(uploadPath)) {
                throw new IllegalArgumentException("Invalid file path");
            }

            Files.copy(file.getInputStream(), filePath);

            Resume resume = new Resume();
            resume.setUserId(userId);
            resume.setFileName(originalFileName);
            resume.setFilePath(filePath.toString());

            return resumeRepository.save(resume);

        } catch (IOException exception) {
            throw new RuntimeException("Failed to upload resume", exception);
        }
    }

    // Get logged-in user's resumes
    public List<Resume> getMyResumes(Long userId) {
        return resumeRepository.findByUserId(userId);
    }

    // Download resume
    public Resource downloadResume(Long resumeId, Long userId) {

        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() ->
                        new ResumeNotFoundException("Resume not found"));

        if (!resume.getUserId().equals(userId)) {
            throw new AccessDeniedException(
                    "You are not allowed to download this resume");
        }

        try {
            Path filePath = Paths.get(resume.getFilePath())
                    .toAbsolutePath()
                    .normalize();

            Resource resource = new UrlResource(filePath.toUri());

            if (!resource.exists() || !resource.isReadable()) {
                throw new ResumeNotFoundException("Resume file not found");
            }

            return resource;

        } catch (IOException exception) {
            throw new RuntimeException("Failed to download resume", exception);
        }
    }

    // Delete resume
    public void deleteResume(Long resumeId, Long userId) {

        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() ->
                        new ResumeNotFoundException("Resume not found"));

        if (!resume.getUserId().equals(userId)) {
            throw new AccessDeniedException(
                    "You are not allowed to delete this resume");
        }

        try {
            Path filePath = Paths.get(resume.getFilePath())
                    .toAbsolutePath()
                    .normalize();

            Files.deleteIfExists(filePath);

            resumeRepository.delete(resume);

        } catch (IOException exception) {
            throw new RuntimeException("Failed to delete resume", exception);
        }
    }
}
