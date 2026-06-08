package com.mockmate.knowledge.model;

import com.mockmate.common.model.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "interview_knowledge_base")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class InterviewKnowledgeBase extends BaseEntity {

    @Column(name = "company_name", nullable = false, length = 200)
    private String companyName;

    @Column(name = "interview_style", columnDefinition = "TEXT")
    private String interviewStyle;  // 该公司的面试风格描述

    @Column(name = "common_questions", columnDefinition = "TEXT")
    private String commonQuestions;  // JSON: [{question, category, difficulty, answer}]

    @Column(nullable = false, length = 20)
    private String source;  // CRAWLED, USER_UPLOAD, MANUAL

    @Column(length = 500)
    private String tags;  // 逗号分隔标签：后端,Java,算法

    @Column(name = "source_url", length = 1000)
    private String sourceUrl;

    @Column(length = 100)
    private String position;  // 岗位方向：后端开发/前端开发/算法
}
