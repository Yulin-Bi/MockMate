package com.mockmate.knowledge.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CrawlRequest {
    @NotBlank(message = "企业名称不能为空")
    private String companyName;
    private String sourceUrl;
    private String position;
}
