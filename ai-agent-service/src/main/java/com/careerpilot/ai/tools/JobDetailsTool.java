
package com.careerpilot.ai.tools;

import java.util.List;

import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import com.careerpilot.ai.client.CareerJobClient;
import com.careerpilot.ai.dto.CareerJobResponseDto;

@Component
public class JobDetailsTool {

    private final CareerJobClient careerJobClient;

    public JobDetailsTool(CareerJobClient careerJobClient) {
        this.careerJobClient = careerJobClient;
    }

    @Tool(
        name = "getJobDetails",
        description = """
            Retrieve complete details of a specific job using its job ID.
            Use this tool when the user asks about a particular job,
            including its description, company, salary, location,
            employment type, or required skills.
            Always return information from the actual job record.
            """
    )
    public CareerJobResponseDto getJobDetails(

            @ToolParam(
                description = "Unique ID of the job",
                required = true
            )
            Long jobId,

            ToolContext toolContext) {

        String token = (String) toolContext
                .getContext()
                .get("authorization");

        if (token == null || token.isBlank()) {
            throw new IllegalStateException(
                    "Authorization token is missing");
        }

        List<CareerJobResponseDto> jobs =
                careerJobClient.getAllJobs(token);

        return jobs.stream()
                .filter(job -> job.getId().equals(jobId))
                .findFirst()
                .orElse(null);
    }
}
