
package com.careerpilot.ai.tools;

import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import com.careerpilot.ai.service.JobMatchingService;

@Component
public class JobRecommendationTool {

    private final JobMatchingService jobMatchingService;

    public JobRecommendationTool(
            JobMatchingService jobMatchingService) {

        this.jobMatchingService = jobMatchingService;
    }

    @Tool(
        name = "recommendJobs",
        description = """
            Recommend and rank available jobs based on the user's
            uploaded resume.

            Use this tool when the user asks for:
            - Job recommendations based on their resume.
            - Jobs matching their skills and experience.
            - Resume-based job matching.
            - Matching scores for available jobs.
            - Missing skills and suggestions for improvement.

            The user must provide a valid resume ID.
            Always use the actual results returned by this tool.
            Never invent job recommendations or match scores.
            """
    )
    public String recommendJobs(

            @ToolParam(
                description = "ID of the user's uploaded resume",
                required = true
            )
            Long resumeId,

            ToolContext toolContext) {

        String token = (String) toolContext
                .getContext()
                .get("authorization");

        if (token == null || token.isBlank()) {
            throw new IllegalStateException(
                    "Authorization token is missing");
        }

        return jobMatchingService.matchJobs(resumeId, token);
    }
}
