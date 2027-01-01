package com.careerpilot.gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions;
import org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions;

import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import static org.springframework.cloud.gateway.server.mvc.filter.BeforeFilterFunctions.uri;
import static org.springframework.cloud.gateway.server.mvc.filter.BeforeFilterFunctions.stripPrefix;
import static org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions.route;
import static org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions.http;
import static org.springframework.web.servlet.function.RequestPredicates.path;

@Configuration
public class GatewayRoutesConfig {

    @Bean
    public RouterFunction<ServerResponse> gatewayRoutes() {

        RouterFunction<ServerResponse> userRoutes =
                route("user-service")
                .route(path("/api/users/**"), http())
                .before(uri("lb://USER-SERVICE"))
                .build()

                .and(route("user-auth-service")
                .route(path("/api/auth/**"), http())
                .before(uri("lb://USER-SERVICE"))
                .build());

        RouterFunction<ServerResponse> careerRoutes =
                route("career-service")
                .route(path("/api/jobs/**"), http())
                .before(uri("lb://CAREER-SERVICE"))
                .build()

                .and(route("career-resume-service")
                .route(path("/api/resumes/**"), http())
                .before(uri("lb://CAREER-SERVICE"))
                .build())

                .and(route("career-application-service")
                .route(path("/api/applications/**"), http())
                .before(uri("lb://CAREER-SERVICE"))
                .build());

        RouterFunction<ServerResponse> aiRoutes =
                route("ai-agent-service")
                .route(path("/api/ai/**"), http())
                .before(uri("lb://AI-AGENT-SERVICE"))
                .build();

        return userRoutes
                .and(careerRoutes)
                .and(aiRoutes);
    }
}