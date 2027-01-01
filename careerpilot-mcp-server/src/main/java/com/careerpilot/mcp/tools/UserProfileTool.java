package com.careerpilot.mcp.tools;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.context.McpSyncRequestContext;
import org.springframework.stereotype.Component;

import com.careerpilot.mcp.client.UserProfileClient;
import com.careerpilot.mcp.dto.UserProfileResponseDto;
import com.careerpilot.mcp.service.McpAuthorizationService;

@Component
public class UserProfileTool {

    private final UserProfileClient userProfileClient;
    private final McpAuthorizationService authorizationService;

    public UserProfileTool(
            UserProfileClient userProfileClient,
            McpAuthorizationService authorizationService) {

        this.userProfileClient = userProfileClient;
        this.authorizationService = authorizationService;
    }

    @McpTool(
        name = "getMyProfile",
        description = """
            Retrieve the authenticated user's CareerPilot profile.

            Use this tool when the user asks:
            - Show my profile.
            - What is my registered email?
            - What is my name?
            - Show my account details.

            Return actual profile details from User Service.
            Never ask the model to provide a user ID.
            """
    )
    public UserProfileResponseDto getMyProfile(
            McpSyncRequestContext requestContext) {

        String token =
                authorizationService.getAuthorizationToken(requestContext);

        return userProfileClient.getMyProfile(token);
    }
}