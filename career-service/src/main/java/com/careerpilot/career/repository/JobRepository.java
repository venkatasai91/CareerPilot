package com.careerpilot.career.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.careerpilot.career.entity.Job;

public interface JobRepository extends JpaRepository<Job,Long> {

}
