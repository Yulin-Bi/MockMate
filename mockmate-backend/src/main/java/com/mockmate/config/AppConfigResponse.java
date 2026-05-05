package com.mockmate.config;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class AppConfigResponse {
    private Long id;
    private String providerName;
    private String baseUrl;
    private String modelName;
}
