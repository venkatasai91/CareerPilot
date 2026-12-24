package com.careerpilot.career.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.careerpilot.career.entity.Application;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

	List<Application> findByUserId(Long userId);

	boolean existsByUserIdAndJob_Id(Long userId,Long jobId);

}
