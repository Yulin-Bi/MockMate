package com.mockmate.interview.model;

import com.mockmate.common.model.BaseEntity;
import com.mockmate.material.model.Material;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "interview_sessions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InterviewSession extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "config_id")
    private InterviewConfig config;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resume_material_id")
    private Material resumeMaterial;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "jd_material_id")
    private Material jdMaterial;

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String status = "IN_PROGRESS";

    @Column(name = "started_at")
    private LocalDateTime startedAt;

    @Column(name = "ended_at")
    private LocalDateTime endedAt;

    @Column(name = "total_questions")
    @Builder.Default
    private Integer totalQuestions = 0;

    @Column(name = "weakness_tags", columnDefinition = "TEXT")
    private String weaknessTags;
}
