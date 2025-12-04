package com.algotrading.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "angelone")
public class AngelOneConfig {
    private String apiUrl;
    private String apiKey;
    private String websocketUrl;
}
