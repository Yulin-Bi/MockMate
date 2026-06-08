package com.mockmate.interview.repository;

import com.mockmate.interview.model.InterviewWeakness;
import com.mockmate.interview.model.InterviewSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InterviewWeaknessRepository extends JpaRepository<InterviewWeakness, Long> {
    List<InterviewWeakness> findBySessionId(Long sessionId);
    List<InterviewWeakness> findByAddressedFalseOrderByCreatedAtDesc();
    void deleteBySession(InterviewSession session);
}
