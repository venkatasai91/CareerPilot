package com.careerpilot.career.dto;

import java.time.LocalDateTime;



public class ResumeResponseDto {

	private Long id;
	private String fileName;
	private LocalDateTime uploadedAt;

	public ResumeResponseDto(Long id, String fileName, LocalDateTime uploadedAt) {

		this.id = id;
		this.fileName = fileName;
		this.uploadedAt = uploadedAt;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getFileName() {
		return fileName;
	}

	public void setFileName(String fileName) {
		this.fileName = fileName;
	}

	public LocalDateTime getUploadedAt() {
		return uploadedAt;
	}

	public void setUploadedAt(LocalDateTime uploadedAt) {
		this.uploadedAt = uploadedAt;
	}



}
