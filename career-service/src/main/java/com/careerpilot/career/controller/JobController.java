package com.careerpilot.career.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.careerpilot.career.dto.JobRequestDto;
import com.careerpilot.career.dto.JobResponseDto;
import com.careerpilot.career.service.JobService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/jobs")
public class JobController {

	private final JobService jobService;

	public JobController(JobService jobService) {
		this.jobService = jobService;
	}

	@PostMapping
	public ResponseEntity<JobResponseDto> createJob(@Valid @RequestBody JobRequestDto dto){

		JobResponseDto response=jobService.createJob(dto);

		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	@GetMapping
	public ResponseEntity<List<JobResponseDto>> getAllJobs() {

	    List<JobResponseDto> jobs = jobService.getAllJobs();

	    return ResponseEntity.ok(jobs);
	}

	@GetMapping("/{id}")
	public ResponseEntity<JobResponseDto> getJobById(@PathVariable Long id) {

	    JobResponseDto job = jobService.getJobById(id);

	    return ResponseEntity.ok(job);
	}

	@PutMapping("/{id}")
	public ResponseEntity<JobResponseDto> updateJob(
	        @PathVariable Long id,
	        @Valid @RequestBody JobRequestDto dto) {

	    JobResponseDto updatedJob = jobService.updateJob(id, dto);

	    return ResponseEntity.ok(updatedJob);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteJob(@PathVariable Long id) {

	    jobService.deleteJob(id);

	    return ResponseEntity.noContent().build();
	}

}
