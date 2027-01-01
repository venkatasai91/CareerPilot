
package com.careerpilot.mcp.tools;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.ai.mcp.annotation.context.McpSyncRequestContext;
import org.springframework.stereotype.Component;

import com.careerpilot.mcp.dto.JobResponseDto;
import com.careerpilot.mcp.service.CareerJobService;
import com.careerpilot.mcp.service.McpAuthorizationService;

@Component
public class JobDetailsTool {

    private final CareerJobService careerJobService;
    private final McpAuthorizationService authorizationService;

    public JobDetailsTool(
            CareerJobService careerJobService,
            McpAuthorizationService authorizationService) {

        this.careerJobService = careerJobService;
        this.authorizationService = authorizationService;
    }

    @McpTool(
        name = "getJobDetails",
        description = """
            Retrieve complete details of a job using its unique job ID.
            Use this tool when a user asks about a particular job.
            Return actual details from Career Service.
            Never invent job information.
            """
    )
    public JobResponseDto getJobDetails(

            @McpToolParam(
                description = "Unique ID of the job",
                required = true
            )
            Long jobId,

            McpSyncRequestContext requestContext) {

        String token = authorizationService
                .getAuthorizationToken(requestContext);

        return careerJobService.getJobDetails(
                jobId,
                token
        );
    }
}
