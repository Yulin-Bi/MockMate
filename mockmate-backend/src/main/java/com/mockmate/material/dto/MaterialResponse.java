package com.mockmate.material.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
public class MaterialResponse {
    private Long id;
    private String type;
    private String fileName;
    private String fileType;
    private String title;
    private String summary;
    private LocalDateTime createdAt;
}
