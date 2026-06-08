package com.mockmate.knowledge.dto;

import lombok.Data;

@Data
public class ExtractRequest {
    private String content;  // 面经原文文本
    private String sourceUrl;  // 或面经链接（二选一）
}
