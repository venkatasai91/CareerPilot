package com.careerpilot.career.dto;

import java.time.LocalDateTime;

import com.careerpilot.career.enums.ApplicationStatus;

public class ApplicationResponseDto {

	private Long id;

	private Long jobId;

	private String jobTitle;

	private String company;

	private Long resumeId;

	private String resumeFileName;

	private String coverLetter;

	private LocalDateTime appliedAt;

	private ApplicationStatus status;

	public ApplicationResponseDto(Long id, Long jobId, String jobTitle, String company, Long resumeId,
			String resumeFileName, String coverLetter, LocalDateTime appliedAt, ApplicationStatus status) {

		this.id = id;
		this.jobId = jobId;
		this.jobTitle = jobTitle;
		this.company = company;
		this.resumeId = resumeId;
		this.resumeFileName = resumeFileName;
		this.coverLetter = coverLetter;
		this.appliedAt = appliedAt;
		this.status = status;
	}

	public ApplicationResponseDto() {

	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Long getJobId() {
		return jobId;
	}

	public void setJobId(Long jobId) {
		this.jobId = jobId;
	}

	public String getJobTitle() {
		return jobTitle;
	}

	public void setJobTitle(String jobTitle) {
		this.jobTitle = jobTitle;
	}

	public String getCompany() {
		return company;
	}

	public void setCompany(String company) {
		this.company = company;
	}

	public Long getResumeId() {
		return resumeId;
	}

	public void setResumeId(Long resumeId) {
		this.resumeId = resumeId;
	}

	public String getResumeFileName() {
		return resumeFileName;
	}

	public void setResumeFileName(String resumeFileName) {
		this.resumeFileName = resumeFileName;
	}

	public String getCoverLetter() {
		return coverLetter;
	}

	public void setCoverLetter(String coverLetter) {
		this.coverLetter = coverLetter;
	}

	public LocalDateTime getAppliedAt() {
		return appliedAt;
	}

	public void setAppliedAt(LocalDateTime appliedAt) {
		this.appliedAt = appliedAt;
	}

	public ApplicationStatus getStatus() {
		return status;
	}

	public void setStatus(ApplicationStatus status) {
		this.status = status;
	}





}
