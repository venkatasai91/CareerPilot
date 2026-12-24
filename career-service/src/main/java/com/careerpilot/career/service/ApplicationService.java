
package com.careerpilot.career.service;

import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.careerpilot.career.dto.ApplicationRequestDto;
import com.careerpilot.career.dto.ApplicationResponseDto;
import com.careerpilot.career.entity.Application;
import com.careerpilot.career.entity.Job;
import com.careerpilot.career.entity.Resume;
import com.careerpilot.career.enums.ApplicationStatus;
import com.careerpilot.career.exception.ApplicationNotFoundException;
import com.careerpilot.career.exception.JobNotFoundException;
import com.careerpilot.career.exception.ResumeNotFoundException;
import com.careerpilot.career.repository.ApplicationRepository;
import com.careerpilot.career.repository.JobRepository;
import com.careerpilot.career.repository.ResumeRepository;

@Service
@Transactional
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final JobRepository jobRepository;
    private final ResumeRepository resumeRepository;

    public ApplicationService(
            ApplicationRepository applicationRepository,
            JobRepository jobRepository,
            ResumeRepository resumeRepository) {

        this.applicationRepository = applicationRepository;
        this.jobRepository = jobRepository;
        this.resumeRepository = resumeRepository;
    }

    // 1. Apply for a job
    public ApplicationResponseDto applyForJob(
            ApplicationRequestDto dto, Long userId) {

        // Check whether the job exists
        Job job = jobRepository.findById(dto.getJobId())
                .orElseThrow(() ->
                        new JobNotFoundException(
                                "Job not found with ID: " + dto.getJobId()));

        // Prevent duplicate applications
        if (applicationRepository.existsByUserIdAndJob_Id(
                userId, dto.getJobId())) {

            throw new IllegalArgumentException(
                    "You have already applied for this job");
        }

        // Validate optional resume
        Resume resume = null;

        if (dto.getResumeId() != null) {

            resume = resumeRepository.findById(dto.getResumeId())
                    .orElseThrow(() ->
                            new ResumeNotFoundException(
                                    "Resume not found with ID: "
                                            + dto.getResumeId()));

            // Verify resume ownership
            if (!resume.getUserId().equals(userId)) {
                throw new AccessDeniedException(
                        "You cannot use another user's resume");
            }
        }

        // Create application
        Application application = new Application();

        application.setUserId(userId);
        application.setJob(job);
        application.setResume(resume);
        application.setCoverLetter(dto.getCoverLetter());

        // Save application
        Application savedApplication =
                applicationRepository.save(application);

        return convertToResponseDto(savedApplication);
    }

    // 2. Get all applications belonging to a user
    @Transactional(readOnly = true)
    public List<ApplicationResponseDto> getMyApplications(Long userId) {

        return applicationRepository.findByUserId(userId)
                .stream()
                .map(this::convertToResponseDto)
                .toList();
    }

    // 3. Get application by ID with ownership verification
    @Transactional(readOnly = true)
    public ApplicationResponseDto getApplicationById(
            Long applicationId, Long userId) {

        Application application = applicationRepository
                .findById(applicationId)
                .orElseThrow(() ->
                new ApplicationNotFoundException(
                        "Application not found with ID: " + applicationId));

        if (!application.getUserId().equals(userId)) {
            throw new AccessDeniedException(
                    "You cannot access another user's application");
        }

        return convertToResponseDto(application);
    }

    // 4. Withdraw an application
    public ApplicationResponseDto withdrawApplication(
            Long applicationId, Long userId) {

        Application application = applicationRepository
                .findById(applicationId)
                .orElseThrow(() ->
                new ApplicationNotFoundException(
                        "Application not found with ID: " + applicationId));

        if (!application.getUserId().equals(userId)) {
            throw new AccessDeniedException(
                    "You cannot withdraw another user's application");
        }

        if (application.getStatus() == ApplicationStatus.WITHDRAWN) {
            throw new IllegalArgumentException(
                    "Application is already withdrawn");
        }

        if (application.getStatus() == ApplicationStatus.ACCEPTED ||
                application.getStatus() == ApplicationStatus.REJECTED) {

            throw new IllegalArgumentException(
                    "Cannot withdraw a completed application");
        }

        application.setStatus(ApplicationStatus.WITHDRAWN);

        Application updatedApplication =
                applicationRepository.save(application);

        return convertToResponseDto(updatedApplication);
    }

    // 5. Admin updates application status
    public ApplicationResponseDto updateApplicationStatus(
            Long applicationId, ApplicationStatus status) {

        Application application = applicationRepository
                .findById(applicationId)
                .orElseThrow(() ->
                new ApplicationNotFoundException(
                        "Application not found with ID: " + applicationId));

        if (status == null || status == ApplicationStatus.APPLIED ||
                status == ApplicationStatus.WITHDRAWN) {

            throw new IllegalArgumentException(
                    "Invalid application status update");
        }

        if (application.getStatus() == ApplicationStatus.WITHDRAWN) {
            throw new IllegalArgumentException(
                    "Cannot update a withdrawn application");
        }

        application.setStatus(status);

        Application updatedApplication =
                applicationRepository.save(application);

        return convertToResponseDto(updatedApplication);
    }

    // Convert Application entity into response DTO
    private ApplicationResponseDto convertToResponseDto(
            Application application) {

        Long resumeId = null;
        String resumeFileName = null;

        if (application.getResume() != null) {
            resumeId = application.getResume().getId();
            resumeFileName = application.getResume().getFileName();
        }

        return new ApplicationResponseDto(
                application.getId(),
                application.getJob().getId(),
                application.getJob().getTitle(),
                application.getJob().getCompany(),
                resumeId,
                resumeFileName,
                application.getCoverLetter(),
                application.getAppliedAt(),
                application.getStatus()
        );
    }
}
