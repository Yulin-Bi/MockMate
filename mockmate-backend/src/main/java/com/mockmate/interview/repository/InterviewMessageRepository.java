package com.mockmate.interview.repository;

import com.mockmate.interview.model.InterviewMessage;
import com.mockmate.interview.model.InterviewSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InterviewMessageRepository extends JpaRepository<InterviewMessage, Long> {
    List<InterviewMessage> findBySessionIdOrderByRoundAsc(Long sessionId);
    void deleteBySession(InterviewSession session);
}
