package com.mockmate.interview.repository;

import com.mockmate.interview.model.InterviewPromptTree;
import com.mockmate.interview.model.InterviewSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InterviewPromptTreeRepository extends JpaRepository<InterviewPromptTree, Long> {
    List<InterviewPromptTree> findBySessionIdAndRound(Long sessionId, Integer round);
    List<InterviewPromptTree> findBySessionIdOrderByRoundAscDepthAsc(Long sessionId);
    void deleteBySession(InterviewSession session);
}
