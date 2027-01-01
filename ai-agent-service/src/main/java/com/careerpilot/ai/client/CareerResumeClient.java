
package com.careerpilot.ai.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

import com.careerpilot.ai.dto.CareerResumeResponseDto;

@FeignClient(
        name = "career-service",
        contextId = "careerResumeClient",
        url = "${career.service.base-url}"
)
public interface CareerResumeClient {

    @GetMapping("/api/resumes/my-resumes")
    List<CareerResumeResponseDto> getMyResumes(
            @RequestHeader("Authorization") String token);

    @GetMapping("/api/resumes/{resumeId}/download")
    byte[] downloadResume(
            @PathVariable("resumeId") Long resumeId,
            @RequestHeader("Authorization") String token);
}
