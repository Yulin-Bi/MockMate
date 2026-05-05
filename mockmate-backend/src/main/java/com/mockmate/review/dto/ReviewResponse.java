package com.mockmate.review.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
public class ReviewResponse {
    private Long sessionId;
    private String status;
    private int totalQuestions;
    private List<ReviewConversation> conversations;
    private List<ReviewWeakness> weaknesses;
    private List<List<PromptTreeNode>> promptTrees;  // one tree per round
    private LocalDateTime startedAt;
    private LocalDateTime endedAt;
    private LocalDateTime createdAt;

    @Data
    @Builder
    @AllArgsConstructor
    public static class ReviewConversation {
        private Integer round;
        private String question;
        private String userAnswer;
        private String evaluation;
        private String correctAnswer;
    }

    @Data
    @Builder
    @AllArgsConstructor
    public static class ReviewWeakness {
        private Long id;
        private String tag;
        private String description;
        private Integer roundDetected;
        private Double confidence;
        private boolean addressed;
    }

    @Data
    @Builder
    @AllArgsConstructor
    public static class PromptTreeNode {
        private Long id;
        private String question;
        private String questionType;
        private Integer depth;
        private Integer orderIndex;
    }
}
