package com.nttdata.transactions_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {
    @Bean
    public WebClient riskWebClient() {
        return WebClient.builder()
                .baseUrl("http://localhost:8084")
                .build();
    }
}
