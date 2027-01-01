package com.careerpilot.mcp.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import com.careerpilot.mcp.dto.UserProfileResponseDto;

@Component
public class UserProfileClient {

    private final RestClient restClient;

    public UserProfileClient(
            RestClient.Builder restClientBuilder,
            @Value("${user.service.base-url}") String baseUrl) {

        this.restClient = restClientBuilder
                .baseUrl(baseUrl)
                .build();
    }

    public UserProfileResponseDto getMyProfile(String token) {

        return restClient.get()
                .uri("/api/users/profile")
                .header(HttpHeaders.AUTHORIZATION, token)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(UserProfileResponseDto.class);
    }
}