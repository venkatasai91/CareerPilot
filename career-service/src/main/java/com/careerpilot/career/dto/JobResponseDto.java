package com.careerpilot.career.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.careerpilot.career.enums.EmploymentType;



public class JobResponseDto {

	private Long id;
	private String title;
	private String company;
	private String location;
	private String description;
	private BigDecimal salary;

	private EmploymentType employmentType;
	private LocalDateTime createdAt;


	public JobResponseDto() {
	}

	public JobResponseDto(Long id, String title, String company, String location, String description, BigDecimal salary,
			EmploymentType employmentType, LocalDateTime createdAt) {
		this.id = id;
		this.title = title;
		this.company = company;
		this.location = location;
		this.description = description;
		this.salary = salary;
		this.employmentType = employmentType;
		this.createdAt = createdAt;
	}

	public Long getId() {
		return id;
	}


	public void setId(Long id) {
		this.id = id;
	}


	public String getTitle() {
		return title;
	}


	public void setTitle(String title) {
		this.title = title;
	}


	public String getCompany() {
		return company;
	}


	public void setCompany(String company) {
		this.company = company;
	}


	public String getLocation() {
		return location;
	}


	public void setLocation(String location) {
		this.location = location;
	}


	public String getDescription() {
		return description;
	}


	public void setDescription(String description) {
		this.description = description;
	}


	public BigDecimal getSalary() {
		return salary;
	}


	public void setSalary(BigDecimal salary) {
		this.salary = salary;
	}


	public EmploymentType getEmploymentType() {
		return employmentType;
	}


	public void setEmploymentType(EmploymentType employmentType) {
		this.employmentType = employmentType;
	}


	public LocalDateTime getCreatedAt() {
		return createdAt;
	}


	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}




}
