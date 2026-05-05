package com.mockmate.interview.repository;

import com.mockmate.interview.model.InterviewEvaluation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InterviewEvaluationRepository extends JpaRepository<InterviewEvaluation, Long> {
    List<InterviewEvaluation> findBySessionIdOrderByRoundAsc(Long sessionId);
}
