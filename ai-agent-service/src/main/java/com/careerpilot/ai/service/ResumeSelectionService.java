
package com.careerpilot.ai.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.careerpilot.ai.client.CareerResumeClient;
import com.careerpilot.ai.dto.CareerResumeResponseDto;

@Service
public class ResumeSelectionService {

    private final CareerResumeClient careerResumeClient;

    private final ResumeTextExtractionService extractionService;

    public ResumeSelectionService(
            CareerResumeClient careerResumeClient,
            ResumeTextExtractionService extractionService) {

        this.careerResumeClient = careerResumeClient;
        this.extractionService = extractionService;
    }

    // Get resumes belonging to the logged-in user

    public List<CareerResumeResponseDto> getMyResumes(String token) {

        return careerResumeClient.getMyResumes(token);
    }

    // Download selected resume and extract its text

    public String getResumeText(Long resumeId, String token) {

        byte[] pdfBytes =
                careerResumeClient.downloadResume(resumeId, token);

        return extractionService.extractText(pdfBytes);
    }
}
