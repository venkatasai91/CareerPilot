package com.careerpilot.mcp.client;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import com.careerpilot.mcp.dto.ApplicationResponseDto;

@Component
public class CareerApplicationClient {

    private final RestClient restClient;

    public CareerApplicationClient(
            RestClient.Builder restClientBuilder,
            @Value("${career.service.base-url}") String baseUrl) {

        this.restClient = restClientBuilder
                .baseUrl(baseUrl)
                .build();
    }

    public List<ApplicationResponseDto> getMyApplications(String token) {

        List<ApplicationResponseDto> applications = restClient.get()
                .uri("/api/applications/my-applications")
                .header(HttpHeaders.AUTHORIZATION, token)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(new ParameterizedTypeReference<List<ApplicationResponseDto>>() {
                });

        return applications == null ? List.of() : applications;
    }
}