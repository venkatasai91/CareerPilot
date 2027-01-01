package com.careerpilot.mcp.tools;

import java.util.List;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.context.McpSyncRequestContext;
import org.springframework.stereotype.Component;

import com.careerpilot.mcp.client.CareerApplicationClient;
import com.careerpilot.mcp.dto.ApplicationResponseDto;
import com.careerpilot.mcp.service.McpAuthorizationService;

@Component
public class ApplicationStatusTool {

    private final CareerApplicationClient careerApplicationClient;
    private final McpAuthorizationService authorizationService;

    public ApplicationStatusTool(
            CareerApplicationClient careerApplicationClient,
            McpAuthorizationService authorizationService) {

        this.careerApplicationClient = careerApplicationClient;
        this.authorizationService = authorizationService;
    }

    @McpTool(
        name = "getMyApplications",
        description = """
            Retrieve the authenticated user's job applications.

            Use this tool when the user asks:
            - What jobs have I applied for?
            - What is my application status?
            - Show my applications.
            - Have I been shortlisted or accepted?

            Return actual application details from Career Service.
            Never invent application statuses.
            """
    )
    public List<ApplicationResponseDto> getMyApplications(
            McpSyncRequestContext requestContext) {

        String token =
                authorizationService.getAuthorizationToken(requestContext);

        return careerApplicationClient.getMyApplications(token);
    }
}