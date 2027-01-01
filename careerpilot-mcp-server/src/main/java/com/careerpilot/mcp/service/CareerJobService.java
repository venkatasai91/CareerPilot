
package com.careerpilot.mcp.service;

import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;

import com.careerpilot.mcp.client.CareerJobClient;
import com.careerpilot.mcp.dto.JobResponseDto;

@Service
public class CareerJobService {

    private final CareerJobClient careerJobClient;

    public CareerJobService(CareerJobClient careerJobClient) {
        this.careerJobClient = careerJobClient;
    }

    public List<JobResponseDto> searchJobs(
            String title,
            String location,
            String token) {

        List<JobResponseDto> jobs =
                careerJobClient.getAllJobs(token);

        return jobs.stream()

                .filter(job ->
                        title == null || title.isBlank()
                        || containsIgnoreCase(job.getTitle(), title)
                        || containsIgnoreCase(
                                job.getDescription(), title))

                .filter(job ->
                        location == null || location.isBlank()
                        || containsIgnoreCase(
                                job.getLocation(), location))

                .toList();
    }

    public JobResponseDto getJobDetails(
            Long jobId,
            String token) {

        return careerJobClient.getAllJobs(token)
                .stream()
                .filter(job -> jobId.equals(job.getId()))
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Job not found with ID: " + jobId
                        )
                );
    }

    private boolean containsIgnoreCase(
            String value,
            String searchText) {

        return value != null
                && value.toLowerCase(Locale.ROOT)
                        .contains(searchText.trim()
                                .toLowerCase(Locale.ROOT));
    }
}
