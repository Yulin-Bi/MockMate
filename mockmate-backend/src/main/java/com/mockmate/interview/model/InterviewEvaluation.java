package com.mockmate.interview.model;

import com.mockmate.common.model.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "interview_evaluations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InterviewEvaluation extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false)
    private InterviewSession session;

    @Column(nullable = false)
    private Integer round;  // which question round this evaluation is for

    @Lob
    @Column(name = "user_answer", columnDefinition = "TEXT")
    private String userAnswer;

    @Lob
    @Column(name = "evaluation", columnDefinition = "TEXT")
    private String evaluation;  // AI's evaluation of user's answer

    @Lob
    @Column(name = "correct_answer", columnDefinition = "TEXT")
    private String correctAnswer;  // AI's model answer / correct approach

    @Lob
    @Column(name = "follow_up_candidates", columnDefinition = "TEXT")
    private String followUpCandidates;  // JSON: possible follow-up questions tree

    @Column(name = "weakness_tags", columnDefinition = "TEXT")
    private String weaknessTags;  // JSON: weakness tags identified from this answer
}
