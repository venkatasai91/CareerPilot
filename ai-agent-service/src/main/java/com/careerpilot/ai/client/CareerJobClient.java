
package com.careerpilot.ai.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

import com.careerpilot.ai.dto.CareerJobResponseDto;

@FeignClient(
        name = "career-service",
        contextId = "careerJobClient",
        url = "${career.service.base-url}"
)
public interface CareerJobClient {

    @GetMapping("/api/jobs")
    List<CareerJobResponseDto> getAllJobs(
            @RequestHeader("Authorization") String token);
}
