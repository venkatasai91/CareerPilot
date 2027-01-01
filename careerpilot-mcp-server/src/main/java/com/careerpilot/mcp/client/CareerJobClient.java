
package com.careerpilot.mcp.client;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import com.careerpilot.mcp.dto.JobResponseDto;

@Component
public class CareerJobClient {

    private final RestClient restClient;

    public CareerJobClient(
            RestClient.Builder restClientBuilder,
            @Value("${career.service.base-url}") String baseUrl) {

        this.restClient = restClientBuilder
                .baseUrl(baseUrl)
                .build();
    }

    public List<JobResponseDto> getAllJobs(String token) {

        List<JobResponseDto> jobs = restClient.get()
                .uri("/api/jobs")
                .header(HttpHeaders.AUTHORIZATION, token)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(new ParameterizedTypeReference<
                        List<JobResponseDto>>() {
                });

        return jobs == null ? List.of() : jobs;
    }
}
