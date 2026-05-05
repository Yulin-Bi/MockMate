package com.mockmate.interview.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
public class InterviewSessionResponse {
    private Long sessionId;
    private String status;
    private int currentRound;
    private int totalQuestions;
    private String lastQuestion;
    private String evaluation;       // last round evaluation
    private String correctAnswer;    // last round correct answer
    private LocalDateTime createdAt;
}
