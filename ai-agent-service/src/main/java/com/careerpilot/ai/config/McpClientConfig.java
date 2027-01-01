package com.careerpilot.ai.config;

import java.util.Map;

import org.springframework.ai.mcp.customizer.McpClientCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.careerpilot.ai.mcp.McpRequestAuthorizationContext;

import io.modelcontextprotocol.client.McpClient;
import io.modelcontextprotocol.client.transport.customizer.McpSyncHttpClientRequestCustomizer;
import io.modelcontextprotocol.common.McpTransportContext;

@Configuration
public class McpClientConfig {

    @Bean
    public McpClientCustomizer<McpClient.SyncSpec> syncClientCustomizer() {

        return (name, syncSpec) -> syncSpec.transportContextProvider(() -> {

            String authorization =
                    McpRequestAuthorizationContext.getAuthorization();

            if (authorization == null || authorization.isBlank()) {
                return McpTransportContext.EMPTY;
            }

            return McpTransportContext.create(
                    Map.of("authorization", authorization)
            );
        });
    }

    @Bean
    public McpSyncHttpClientRequestCustomizer mcpRequestCustomizer() {

        return (requestBuilder, method, endpoint, body, context) -> {

            Object authorization = context.get("authorization");

            if (authorization instanceof String token
                    && !token.isBlank()) {

                requestBuilder.header("Authorization", token);
            }
        };
    }
}