
package com.careerpilot.mcp.tools;

import java.util.List;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.ai.mcp.annotation.context.McpSyncRequestContext;
import org.springframework.stereotype.Component;

import com.careerpilot.mcp.dto.JobResponseDto;
import com.careerpilot.mcp.service.CareerJobService;
import com.careerpilot.mcp.service.McpAuthorizationService;

@Component
public class JobSearchTool {

    private final CareerJobService careerJobService;
    private final McpAuthorizationService authorizationService;

    public JobSearchTool(
            CareerJobService careerJobService,
            McpAuthorizationService authorizationService) {

        this.careerJobService = careerJobService;
        this.authorizationService = authorizationService;
    }

    @McpTool(
        name = "searchJobs",
        description = """
            Search available jobs in CareerPilot.
            Search by job title, skills or location.
            Both filters are optional.
            Use this tool when a user wants to find available jobs.
            Return only actual jobs from Career Service.
            """
    )
    public List<JobResponseDto> searchJobs(

            @McpToolParam(
                description = "Job title or skill, such as Java Developer",
                required = false
            )
            String title,

            @McpToolParam(
                description = "Job location, such as Hyderabad",
                required = false
            )
            String location,

            McpSyncRequestContext requestContext) {

        String token = authorizationService
                .getAuthorizationToken(requestContext);

        return careerJobService.searchJobs(
                title,
                location,
                token
        );
    }
}
