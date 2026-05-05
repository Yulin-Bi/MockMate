package com.mockmate.config;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AppConfigRequest {
    @NotBlank(message = "供应商名称不能为空")
    private String providerName;

    @NotBlank(message = "API Key 不能为空")
    private String apiKeyValue;

    private String baseUrl;
    private String modelName;
}
