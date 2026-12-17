package com.chaoyi.test_w2_9_20.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class Config {

    @Bean
    public RestClient restClient() {
        return RestClient.builder()
            .baseUrl("https://api.deepseek.ai")
            .defaultHeader("Authorization", "Bearer " + "")
            .defaultHeader("Content-Type", "application/json")
            .build();
    }
}
