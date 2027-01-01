package com.careerpilot.ai.tools;

import java.util.List;
import java.util.Objects;

import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import com.careerpilot.ai.client.CareerJobClient;
import com.careerpilot.ai.dto.CareerJobResponseDto;

@Component
public class JobSearchTool {

    private final CareerJobClient careerJobClient;

    public JobSearchTool(CareerJobClient careerJobClient) {
        this.careerJobClient = careerJobClient;
    }

    @Tool(
        name = "searchJobs",
        description = """
            Search available jobs in CareerPilot.
            Use this tool when a user wants to find jobs based on
            job title, skills, or location.
            You can search using title only, location only,
            or both. If the user wants all available jobs,
            leave both filters empty.
            Always use actual results returned by this tool.
            """
    )
    public List<CareerJobResponseDto> searchJobs(

            @ToolParam(
                description = "Job title or skill to search for, such as Java Developer",
                required = false
            )
            String title,

            @ToolParam(
                description = "Job location, such as Hyderabad or Bangalore",
                required = false
            )
            String location,

            ToolContext toolContext) {

        // Step 1: Retrieve JWT from ToolContext
        String token = (String) toolContext
                .getContext()
                .get("authorization");

        if (token == null || token.isBlank()) {
            throw new IllegalStateException(
                    "Authorization token is missing");
        }

        // Step 2: Fetch all jobs from Career Service
        List<CareerJobResponseDto> jobs =
                careerJobClient.getAllJobs(token);

        // Step 3: Filter jobs by title and location
        return jobs.stream()

                .filter(job -> title == null
                        || title.isBlank()
                        || containsIgnoreCase(job.getTitle(), title)
                        || containsIgnoreCase(job.getDescription(), title))

                .filter(job -> location == null
                        || location.isBlank()
                        || containsIgnoreCase(job.getLocation(), location))

                .toList();
    }

    // Helper method for case-insensitive searching
    private boolean containsIgnoreCase(String value, String searchText) {

        return value != null
                && value.toLowerCase()
                        .contains(searchText.trim().toLowerCase());
    }
}