package com.mockmate.knowledge.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class KnowledgeRequest {
    @NotBlank(message = "企业名称不能为空")
    private String companyName;
    private String interviewStyle;
    private String commonQuestions;  // JSON
    private String source;           // CRAWLED / MANUAL
    private String tags;
    private String sourceUrl;
    private String position;
}
