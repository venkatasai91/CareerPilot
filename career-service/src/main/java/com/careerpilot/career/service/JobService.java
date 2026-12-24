
package com.careerpilot.career.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.careerpilot.career.dto.JobRequestDto;
import com.careerpilot.career.dto.JobResponseDto;
import com.careerpilot.career.entity.Job;
import com.careerpilot.career.exception.JobNotFoundException;
import com.careerpilot.career.repository.JobRepository;

@Service
public class JobService {

    private final JobRepository jobRepository;

    public JobService(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
    }

    public JobResponseDto createJob(JobRequestDto dto) {
        Job job = convertToEntity(dto);
        Job savedJob = jobRepository.save(job);
        return convertToResponseDto(savedJob);
    }

    public List<JobResponseDto> getAllJobs() {
        return jobRepository.findAll()
                .stream()
                .map(this::convertToResponseDto)
                .toList();
    }

    public JobResponseDto getJobById(Long id) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new JobNotFoundException(
                        "Job not found with id: " + id
                ));

        return convertToResponseDto(job);
    }

    public JobResponseDto updateJob(Long id, JobRequestDto dto) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new JobNotFoundException(
                        "Job not found with id: " + id
                ));

        job.setTitle(dto.getTitle());
        job.setCompany(dto.getCompany());
        job.setLocation(dto.getLocation());
        job.setDescription(dto.getDescription());
        job.setSalary(dto.getSalary());
        job.setEmploymentType(dto.getEmploymentType());

        Job updatedJob = jobRepository.save(job);

        return convertToResponseDto(updatedJob);
    }

    public void deleteJob(Long id) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new JobNotFoundException(
                        "Job not found with id: " + id
                ));

        jobRepository.delete(job);
    }

    private Job convertToEntity(JobRequestDto dto) {
        Job job = new Job();

        job.setTitle(dto.getTitle());
        job.setCompany(dto.getCompany());
        job.setLocation(dto.getLocation());
        job.setDescription(dto.getDescription());
        job.setSalary(dto.getSalary());
        job.setEmploymentType(dto.getEmploymentType());

        return job;
    }

    private JobResponseDto convertToResponseDto(Job job) {
        return new JobResponseDto(
                job.getId(),
                job.getTitle(),
                job.getCompany(),
                job.getLocation(),
                job.getDescription(),
                job.getSalary(),
                job.getEmploymentType(),
                job.getCreatedAt()
        );
    }
}
