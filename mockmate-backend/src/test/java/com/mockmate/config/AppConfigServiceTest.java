package com.mockmate.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppConfigServiceTest {

    @Mock
    private AppConfigRepository appConfigRepository;

    @InjectMocks
    private AppConfigService appConfigService;

    /**
     * Helper to build an AppConfig with id (since @Builder on subclass
     * doesn't include parent fields).
     */
    private AppConfig newConfig(long id, String configKey, String provider, String key,
                                String url, String model) {
        AppConfig c = AppConfig.builder()
                .configKey(configKey).providerName(provider).apiKeyValue(key)
                .baseUrl(url).modelName(model).build();
        c.setId(id);
        return c;
    }

    @Nested
    @DisplayName("saveOrUpdateConfig")
    class SaveOrUpdate {

        @Test
        @DisplayName("首次保存时应创建新配置并写入 API Key")
        void shouldCreateNewConfigWithApiKey() {
            when(appConfigRepository.findByConfigKey("llm")).thenReturn(Optional.empty());
            when(appConfigRepository.save(any(AppConfig.class))).thenAnswer(inv -> {
                AppConfig c = inv.getArgument(0);
                c.setId(1L);
                return c;
            });

            AppConfigRequest request = new AppConfigRequest();
            request.setProviderName("deepseek");
            request.setApiKeyValue("sk-test-key");
            request.setBaseUrl("https://api.deepseek.com");
            request.setModelName("deepseek-chat");

            AppConfigResponse response = appConfigService.saveOrUpdateConfig(request);

            assertEquals("deepseek", response.getProviderName());
            assertEquals("https://api.deepseek.com", response.getBaseUrl());
            assertEquals("deepseek-chat", response.getModelName());

            ArgumentCaptor<AppConfig> captor = ArgumentCaptor.forClass(AppConfig.class);
            verify(appConfigRepository).save(captor.capture());
            assertEquals("sk-test-key", captor.getValue().getApiKeyValue());
        }

        @Test
        @DisplayName("更新时传入空 API Key 应保留原有 Key")
        void shouldPreserveExistingApiKeyWhenBlank() {
            AppConfig existing = newConfig(2L, "llm", "openai", "sk-old-key",
                    "https://api.openai.com/v1", "gpt-4o");

            when(appConfigRepository.findByConfigKey("llm")).thenReturn(Optional.of(existing));
            when(appConfigRepository.save(any(AppConfig.class))).thenAnswer(inv -> inv.getArgument(0));

            AppConfigRequest request = new AppConfigRequest();
            request.setProviderName("openai");
            request.setApiKeyValue("");  // 留空
            request.setBaseUrl("https://new-api.openai.com/v1");
            request.setModelName("gpt-4o-mini");

            AppConfigResponse response = appConfigService.saveOrUpdateConfig(request);

            assertEquals("gpt-4o-mini", response.getModelName());

            ArgumentCaptor<AppConfig> captor = ArgumentCaptor.forClass(AppConfig.class);
            verify(appConfigRepository).save(captor.capture());
            assertEquals("sk-old-key", captor.getValue().getApiKeyValue(), "API Key 不应被覆盖");
            assertEquals("https://new-api.openai.com/v1", captor.getValue().getBaseUrl(), "Base URL 应被更新");
        }

        @Test
        @DisplayName("更新时传入非空 API Key 应更新 Key")
        void shouldUpdateApiKeyWhenProvided() {
            AppConfig existing = newConfig(3L, "llm", "openai", "sk-old-key",
                    "https://api.openai.com/v1", "gpt-4o");

            when(appConfigRepository.findByConfigKey("llm")).thenReturn(Optional.of(existing));
            when(appConfigRepository.save(any(AppConfig.class))).thenAnswer(inv -> inv.getArgument(0));

            AppConfigRequest request = new AppConfigRequest();
            request.setProviderName("openai");
            request.setApiKeyValue("sk-new-key");

            appConfigService.saveOrUpdateConfig(request);

            ArgumentCaptor<AppConfig> captor = ArgumentCaptor.forClass(AppConfig.class);
            verify(appConfigRepository).save(captor.capture());
            assertEquals("sk-new-key", captor.getValue().getApiKeyValue());
        }

        @Test
        @DisplayName("首次保存时 API Key 为空应抛异常")
        void shouldThrowWhenFirstSaveWithoutApiKey() {
            when(appConfigRepository.findByConfigKey("llm")).thenReturn(Optional.empty());

            AppConfigRequest request = new AppConfigRequest();
            request.setProviderName("openai");
            request.setApiKeyValue("");  // 空

            assertThrows(IllegalArgumentException.class,
                    () -> appConfigService.saveOrUpdateConfig(request),
                    "首次配置必须提供 API Key");
        }

        @Test
        @DisplayName("首次保存时 API Key 为 null 应抛异常")
        void shouldThrowWhenFirstSaveWithNullApiKey() {
            when(appConfigRepository.findByConfigKey("llm")).thenReturn(Optional.empty());

            AppConfigRequest request = new AppConfigRequest();
            request.setProviderName("openai");
            // apiKeyValue 为 null

            assertThrows(IllegalArgumentException.class,
                    () -> appConfigService.saveOrUpdateConfig(request),
                    "首次配置必须提供 API Key");
        }
    }

    @Nested
    @DisplayName("getConfig")
    class GetConfig {

        @Test
        @DisplayName("配置存在时应返回响应")
        void shouldReturnConfigWhenExists() {
            AppConfig config = newConfig(1L, "llm", "deepseek", null,
                    "https://api.deepseek.com", "deepseek-chat");

            when(appConfigRepository.findByConfigKey("llm")).thenReturn(Optional.of(config));

            AppConfigResponse response = appConfigService.getConfig();

            assertEquals("deepseek", response.getProviderName());
            assertEquals("deepseek-chat", response.getModelName());
        }

        @Test
        @DisplayName("配置不存在时应抛异常")
        void shouldThrowWhenNotConfigured() {
            when(appConfigRepository.findByConfigKey("llm")).thenReturn(Optional.empty());

            assertThrows(IllegalArgumentException.class, () -> appConfigService.getConfig());
        }
    }

    @Nested
    @DisplayName("getActiveConfig")
    class GetActiveConfig {

        @Test
        @DisplayName("应返回完整 AppConfig（含 API Key）")
        void shouldReturnConfigWithApiKey() {
            AppConfig config = newConfig(1L, "llm", "deepseek", "sk-secret",
                    null, null);

            when(appConfigRepository.findByConfigKey("llm")).thenReturn(Optional.of(config));

            AppConfig result = appConfigService.getActiveConfig();

            assertEquals("sk-secret", result.getApiKeyValue());
        }
    }
}
