package com.microstock.producto.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    @Value("${app.api.key}")
    private String apiKey;

    @Value("${app.api.key.header}")
    private String apiKeyHeader;

    @Bean
    public WebClient webClient() {
        return WebClient.builder()
                .baseUrl("http://localhost:8082")
                .defaultHeader(apiKeyHeader, apiKey)
                .build();
    }
}
