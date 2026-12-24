package com.careerpilot.career.dto;

import java.math.BigDecimal;

import com.careerpilot.career.enums.EmploymentType;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;



public class JobRequestDto {

	@NotBlank(message = "Title is required")
	@Size(max=150,message = "Job title cannot exceed 150 characters")
	private String title;

	@NotBlank(message = "Company is required")
	@Size(max = 150, message = "Company name cannot exceed 150 characters")
	private String company;

	@NotBlank(message = "Location is required")
	@Size(max = 150, message = "location name cannot exceed 150 characters")
	private String location;

	@NotBlank(message = "Description is required")
	private String description;

	@NotNull(message = "Salary is required")
	@PositiveOrZero(message = "Salary cannot be negative")
	private BigDecimal salary;

	@NotNull(message = "Employment type is required")
	private EmploymentType employmentType;


	public JobRequestDto() {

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



}
