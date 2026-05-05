package com.mockmate.config;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AppConfigService {

    private final AppConfigRepository appConfigRepository;

    @Transactional
    public AppConfigResponse saveOrUpdateConfig(AppConfigRequest request) {
        AppConfig config = appConfigRepository.findByConfigKey("llm")
                .orElseGet(() -> AppConfig.builder().configKey("llm").build());

        config.setProviderName(request.getProviderName());
        config.setApiKeyValue(request.getApiKeyValue());
        config.setBaseUrl(request.getBaseUrl());
        config.setModelName(request.getModelName());

        config = appConfigRepository.save(config);
        return toResponse(config);
    }

    public AppConfigResponse getConfig() {
        AppConfig config = appConfigRepository.findByConfigKey("llm")
                .orElseThrow(() -> new IllegalArgumentException("未配置 API Key"));
        return toResponse(config);
    }

    public AppConfig getActiveConfig() {
        return appConfigRepository.findByConfigKey("llm")
                .orElseThrow(() -> new IllegalArgumentException("请先配置 API Key"));
    }

    private AppConfigResponse toResponse(AppConfig c) {
        return AppConfigResponse.builder()
                .id(c.getId())
                .providerName(c.getProviderName())
                .baseUrl(c.getBaseUrl())
                .modelName(c.getModelName())
                .build();
    }
}
