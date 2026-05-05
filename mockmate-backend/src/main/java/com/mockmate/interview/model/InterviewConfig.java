package com.mockmate.interview.model;

import com.mockmate.common.model.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "interview_configs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InterviewConfig extends BaseEntity {

    @Column(nullable = false, length = 100)
    private String name;

    @Column(name = "question_style", columnDefinition = "TEXT")
    private String questionStyle;

    @Column(name = "focus_areas", columnDefinition = "TEXT")
    private String focusAreas;

    @Column(name = "follow_up_logic", columnDefinition = "TEXT")
    private String followUpLogic;

    @Column(name = "duration_minutes")
    private Integer durationMinutes;

    @Column(nullable = false)
    @Builder.Default
    private boolean active = true;
}
