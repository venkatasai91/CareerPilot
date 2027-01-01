
package com.careerpilot.ai.service;

import java.util.List;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.careerpilot.ai.dto.ResumeAnalysisResponseDto;
import com.careerpilot.ai.dto.ResumeAnalysisHistoryResponseDto;
import com.careerpilot.ai.entity.ResumeAnalysis;
import com.careerpilot.ai.repository.ResumeAnalysisRepository;

@Service
public class ResumeAnalysisService {

    private final ChatClient chatClient;

    private final ResumeAnalysisRepository resumeAnalysisRepository;

    public ResumeAnalysisService(
            ChatClient.Builder chatClientBuilder,
            ResumeAnalysisRepository resumeAnalysisRepository) {

        this.chatClient = chatClientBuilder.build();
        this.resumeAnalysisRepository = resumeAnalysisRepository;
    }

    // Analyze resume and save the result

    public ResumeAnalysisResponseDto analyzeResume(
            String resumeText,
            String fileName,
            Long userId) {

        String prompt = """
                You are an experienced technical recruiter
                and resume reviewer.

                Analyze the following resume carefully.

                Provide feedback using these sections:

                1. Professional Summary
                2. Technical Skills
                3. Projects Evaluation
                4. Strengths
                5. Weaknesses and Missing Information
                6. ATS Compatibility
                7. Suggestions for Improvement
                8. Overall Resume Rating out of 10

                Give practical and honest feedback.
                Do not invent skills, qualifications, or experience.
                Clearly identify missing information.

                Resume Content:
                %s
                """.formatted(resumeText);

        String analysis = chatClient.prompt()
                .user(prompt)
                .call()
                .content();

        ResumeAnalysis resumeAnalysis = new ResumeAnalysis();

        resumeAnalysis.setUserId(userId);
        resumeAnalysis.setFileName(fileName);
        resumeAnalysis.setAnalysis(analysis);

        resumeAnalysisRepository.save(resumeAnalysis);

        return new ResumeAnalysisResponseDto(analysis);
    }

    // Get all resume analyses of a user

    public List<ResumeAnalysisHistoryResponseDto> getMyResumeAnalyses(
            Long userId) {

        return resumeAnalysisRepository
                .findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(resume -> new ResumeAnalysisHistoryResponseDto(
                        resume.getId(),
                        resume.getFileName(),
                        resume.getCreatedAt()))
                .toList();
    }

    // Get one resume analysis

    public ResumeAnalysisResponseDto getResumeAnalysis(
            Long analysisId,
            Long userId) {

        ResumeAnalysis resume = resumeAnalysisRepository
                .findByIdAndUserId(analysisId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Resume analysis not found"));

        return new ResumeAnalysisResponseDto(
                resume.getAnalysis());
    }

    // Delete one resume analysis

    public void deleteResumeAnalysis(
            Long analysisId,
            Long userId) {

        ResumeAnalysis resume = resumeAnalysisRepository
                .findByIdAndUserId(analysisId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Resume analysis not found"));

        resumeAnalysisRepository.delete(resume);
    }
}
