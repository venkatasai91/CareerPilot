package com.careerpilot.career.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.careerpilot.career.entity.Resume;

public interface ResumeRepository extends JpaRepository<Resume, Long> {

	List<Resume> findByUserId(Long userId);

}
