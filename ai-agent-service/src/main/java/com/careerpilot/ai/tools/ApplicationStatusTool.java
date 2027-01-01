
package com.careerpilot.ai.tools;

import java.util.List;

import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import com.careerpilot.ai.client.CareerApplicationClient;
import com.careerpilot.ai.dto.CareerApplicationResponseDto;

@Component
public class ApplicationStatusTool {

    private final CareerApplicationClient careerApplicationClient;

    public ApplicationStatusTool(
            CareerApplicationClient careerApplicationClient) {

        this.careerApplicationClient = careerApplicationClient;
    }

    @Tool(
        name = "getMyApplications",
        description = """
            Retrieve the authenticated user's job applications.

            Use this tool when the user asks about:
            - Their job applications.
            - Application statuses.
            - Companies they have applied to.
            - Shortlisted, rejected, accepted or pending applications.
            - Their application history.

            This tool returns only the authenticated user's applications.
            Always use the actual results returned by this tool.
            Never invent application statuses.
            """
    )
    public List<CareerApplicationResponseDto> getMyApplications(
            ToolContext toolContext) {

        String token = (String) toolContext
                .getContext()
                .get("authorization");

        if (token == null || token.isBlank()) {
            throw new IllegalStateException(
                    "Authorization token is missing");
        }

        return careerApplicationClient.getMyApplications(token);
    }
}
