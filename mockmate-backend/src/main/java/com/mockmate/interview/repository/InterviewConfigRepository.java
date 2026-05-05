package com.mockmate.interview.repository;

import com.mockmate.interview.model.InterviewConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InterviewConfigRepository extends JpaRepository<InterviewConfig, Long> {
    List<InterviewConfig> findByActiveTrueOrderByCreatedAtDesc();
    List<InterviewConfig> findAllByOrderByCreatedAtDesc();
}
