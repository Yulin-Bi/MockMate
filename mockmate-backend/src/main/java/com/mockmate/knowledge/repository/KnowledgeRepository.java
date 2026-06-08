package com.mockmate.knowledge.repository;

import com.mockmate.knowledge.model.InterviewKnowledgeBase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface KnowledgeRepository extends JpaRepository<InterviewKnowledgeBase, Long> {
    List<InterviewKnowledgeBase> findByCompanyNameContainingIgnoreCaseOrderByCreatedAtDesc(String companyName);
    List<InterviewKnowledgeBase> findByTagsContainingIgnoreCaseOrderByCreatedAtDesc(String tag);
    List<InterviewKnowledgeBase> findAllByOrderByCreatedAtDesc();
}
