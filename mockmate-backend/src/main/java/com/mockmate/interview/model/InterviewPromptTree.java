package com.mockmate.interview.model;

import com.mockmate.common.model.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

/**
 * Stores the follow-up prompt tree data.
 * Each record represents a node in the tree of possible follow-up questions.
 */
@Entity
@Table(name = "interview_prompt_trees")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InterviewPromptTree extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false)
    private InterviewSession session;

    @Column(nullable = false)
    private Integer round;  // which question round this tree belongs to

    @Column(name = "parent_node_id")
    private Long parentNodeId;  // self-reference for tree structure, nullable for root

    @Column(nullable = false, length = 500)
    private String question;  // the follow-up question text

    @Column(name = "question_type", length = 50)
    private String questionType;  // e.g., "deep_dive", "clarification", "alternative_view"

    @Column(nullable = false)
    private Integer depth;  // depth level in the tree (0 = root question)

    @Column
    private Integer orderIndex;  // order among siblings
}
