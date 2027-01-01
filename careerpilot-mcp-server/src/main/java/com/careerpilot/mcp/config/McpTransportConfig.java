
package com.careerpilot.mcp.config;

import java.util.Map;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

import org.springframework.ai.mcp.customizer.McpServerCustomizer;
import org.springframework.ai.mcp.server.webmvc.transport.WebMvcStreamableServerTransportProvider;

import io.modelcontextprotocol.common.McpTransportContext;

@Configuration
public class McpTransportConfig {

    @Bean
    public RestClient.Builder restClientBuilder() {
        return RestClient.builder();
    }

    @Bean
    public McpServerCustomizer<WebMvcStreamableServerTransportProvider.Builder>
            transportCustomizer() {

        return builder -> builder.contextExtractor(serverRequest -> {

            String authorization =
                    serverRequest.headers().firstHeader("Authorization");

            if (authorization == null || authorization.isBlank()) {
                return McpTransportContext.EMPTY;
            }

            return McpTransportContext.create(
                    Map.of("authorization", authorization)
            );
        });
    }
}
