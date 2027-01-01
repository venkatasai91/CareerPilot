
package com.careerpilot.ai.service;

import java.util.List;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import com.careerpilot.ai.client.CareerJobClient;
import com.careerpilot.ai.dto.CareerJobResponseDto;

@Service
public class JobMatchingService {

    private final CareerJobClient careerJobClient;
    private final ResumeSelectionService resumeSelectionService;
    private final ChatClient chatClient;

    public JobMatchingService(
            CareerJobClient careerJobClient,
            ResumeSelectionService resumeSelectionService,
            ChatClient.Builder chatClientBuilder) {

        this.careerJobClient = careerJobClient;
        this.resumeSelectionService = resumeSelectionService;
        this.chatClient = chatClientBuilder.build();
    }

    public String matchJobs(Long resumeId, String token) {

        // Step 1: Extract the selected resume text
        String resumeText =
                resumeSelectionService.getResumeText(resumeId, token);

        // Step 2: Retrieve all available jobs
        List<CareerJobResponseDto> jobs =
                careerJobClient.getAllJobs(token);

        if (jobs == null || jobs.isEmpty()) {
            return "No available jobs found for matching.";
        }

        // Step 3: Prepare job details for the AI model
        StringBuilder jobDetails = new StringBuilder();

        for (CareerJobResponseDto job : jobs) {

            jobDetails.append("\nJob ID: ")
                    .append(job.getId());

            jobDetails.append("\nTitle: ")
                    .append(job.getTitle());

            jobDetails.append("\nCompany: ")
                    .append(job.getCompany());

            jobDetails.append("\nLocation: ")
                    .append(job.getLocation());

            jobDetails.append("\nEmployment Type: ")
                    .append(job.getEmploymentType());

            jobDetails.append("\nSalary: ")
                    .append(job.getSalary());

            jobDetails.append("\nDescription: ")
                    .append(job.getDescription());

            jobDetails.append("\n-------------------------\n");
        }

        // Step 4: Prepare the AI prompt
        String prompt = """
                You are an expert AI career advisor.

                Compare the candidate's resume with the available jobs.

                Candidate Resume:
                %s

                Available Jobs:
                %s

                Instructions:

                1. Evaluate every available job.
                2. Rank jobs from highest match to lowest match.
                3. Give each job a match score between 0 and 100.
                4. Explain why the candidate matches the job.
                5. Identify the candidate's matching skills.
                6. Identify missing or weak skills.
                7. Suggest skills the candidate should learn.
                8. Include the exact Job ID for every recommendation.
                9. Do not invent jobs or job details.
                10. Treat match scores as estimates, not probabilities.

                Return the results in a clear, readable format.
                """.formatted(resumeText, jobDetails);

        // Step 5: Generate AI-powered job matching results
        return chatClient.prompt()
                .user(prompt)
                .call()
                .content();
    }
}
