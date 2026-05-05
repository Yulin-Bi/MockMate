package com.mockmate.config;

import com.mockmate.common.model.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

/**
 * Global application config (singleton-like).
 * Stores the LLM API key and preferences.
 * Since MockMate is single-user / open-source, there's no auth.
 */
@Entity
@Table(name = "app_config")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppConfig extends BaseEntity {

    @Column(name = "config_key", unique = true, nullable = false, length = 100)
    private String configKey;  // "llm"

    @Column(name = "provider_name", nullable = false, length = 50)
    @Builder.Default
    private String providerName = "openai";

    @Column(name = "api_key_value", length = 500)
    private String apiKeyValue;

    @Column(name = "base_url", length = 500)
    private String baseUrl;  // e.g., https://api.deepseek.com

    @Column(name = "model_name", length = 100)
    private String modelName;  // e.g., deepseek-chat, gpt-4o-mini
}
