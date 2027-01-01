
package com.careerpilot.ai.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

import com.careerpilot.ai.dto.CareerApplicationResponseDto;

@FeignClient(
        name = "career-service",
        contextId = "careerApplicationClient",
        url = "${career.service.base-url}"
)
public interface CareerApplicationClient {

    @GetMapping("/api/applications/my-applications")
    List<CareerApplicationResponseDto> getMyApplications(
            @RequestHeader("Authorization") String token
    );
}
