package com.mockmate.interview.model;

import com.mockmate.common.model.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "interview_weaknesses")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InterviewWeakness extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false)
    private InterviewSession session;

    @Column(nullable = false, length = 200)
    private String tag;  // weakness tag name, e.g., "Java集合", "项目架构"

    @Column(name = "round_detected")
    private Integer roundDetected;  // which round this weakness was detected

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "confidence")
    private Double confidence;  // how confident the AI is about this weakness

    @Column(nullable = false)
    @Builder.Default
    private boolean addressed = false;  // whether it has been practiced later

    @Column(name = "practice_count")
    @Builder.Default
    private Integer practiceCount = 0;
}
