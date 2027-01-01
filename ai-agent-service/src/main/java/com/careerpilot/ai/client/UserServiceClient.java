package com.careerpilot.ai.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

import com.careerpilot.ai.dto.UserProfileResponseDto;

@FeignClient(
		name="user-service",
		url="${user.service.base-url}"
)
public interface UserServiceClient {

	@GetMapping("/api/users/profile")
	UserProfileResponseDto getCurrentUser(@RequestHeader("Authorization") String authorizationHeader);
	
}
