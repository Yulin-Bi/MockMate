package com.mockmate.interview.model;

import com.mockmate.common.model.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "interview_messages")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InterviewMessage extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false)
    private InterviewSession session;

    @Column(nullable = false)
    private Integer round;  // question round number

    @Column(nullable = false, length = 20)
    private String role;  // AI or USER

    @Lob
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(length = 20)
    @Builder.Default
    private String type = "QUESTION";  // QUESTION, ANSWER, EVALUATION, SYSTEM

    @Column(name = "metadata_json", columnDefinition = "TEXT")
    private String metadataJson;  // additional metadata for prompt tree etc.

    @Column
    private Integer tokensUsed;  // token count for this message
}
