package com.mockmate.knowledge.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data @Builder @AllArgsConstructor
public class KnowledgeResponse {
    private Long id;
    private String companyName;
    private String interviewStyle;
    private String commonQuestions;
    private String source;
    private String tags;
    private String sourceUrl;
    private String position;
    private LocalDateTime createdAt;
}
