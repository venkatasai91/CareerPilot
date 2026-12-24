package com.careerpilot.career.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class ApplicationRequestDto {

	@NotNull(message = "Job ID is required")
	@Positive(message = "Job ID must be positive")
	private Long jobId;

	@Positive(message = "Resume ID must be positive")
	private Long resumeId;

	@Size(max = 2000, message = "Cover letter cannot exceed 2000 characters")
	private String coverLetter;

	public ApplicationRequestDto() {

	}

	public Long getJobId() {
		return jobId;
	}

	public void setJobId(Long jobId) {
		this.jobId = jobId;
	}

	public Long getResumeId() {
		return resumeId;
	}

	public void setResumeId(Long resumeId) {
		this.resumeId = resumeId;
	}

	public String getCoverLetter() {
		return coverLetter;
	}

	public void setCoverLetter(String coverLetter) {
		this.coverLetter = coverLetter;
	}



}
