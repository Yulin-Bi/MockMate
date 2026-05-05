package com.mockmate.interview.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
public class InterviewMessageDto {
    private Long id;
    private Integer round;
    private String role;
    private String type;
    private String content;
    private LocalDateTime createdAt;
}
