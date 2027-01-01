
package com.careerpilot.mcp.service;

import org.springframework.ai.mcp.annotation.context.McpSyncRequestContext;
import org.springframework.stereotype.Service;

@Service
public class McpAuthorizationService {

    public String getAuthorizationToken(
            McpSyncRequestContext requestContext) {

        Object authorization = requestContext
                .transportContext()
                .get("authorization");

        if (!(authorization instanceof String token)
                || token.isBlank()
                || !token.startsWith("Bearer ")) {

            throw new IllegalStateException(
                    "Valid Bearer token is required"
            );
        }

        return token;
    }
}
