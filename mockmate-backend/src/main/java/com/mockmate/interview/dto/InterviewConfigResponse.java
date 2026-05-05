package com.mockmate.interview.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
public class InterviewConfigResponse {
    private Long id;
    private String name;
    private String questionStyle;
    private String focusAreas;
    private String followUpLogic;
    private Integer durationMinutes;
    private boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
