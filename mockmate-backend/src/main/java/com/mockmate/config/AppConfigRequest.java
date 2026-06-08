package com.mockmate.config;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AppConfigRequest {
    @NotBlank(message = "供应商名称不能为空")
    private String providerName;

    private String apiKeyValue;  // 首次配置时必填，更新时可留空（保留原值）

    private String baseUrl;
    private String modelName;
}
