package com.nttdata.transactions_service.service;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class RiskRemoteClient {

    private final WebClient riskWebClient;
    private final RiskService riskService;

    @CircuitBreaker(
            name = "riskCb",
            fallbackMethod = "fallback")
    @Retry(name = "riskRetry")
    @TimeLimiter(name = "riskTimeout")
    public Mono<Boolean> isAllowed(
            String currency,
            String type,
            BigDecimal amount) {

        return riskWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/mock-risk/allowed")
                        .queryParam("currency", currency)
                        .queryParam("type", type)
                        .queryParam("amount", amount)
                        .build())
                .retrieve()
                .bodyToMono(Boolean.class);
    }

    private Mono<Boolean> fallback(
            String currency,
            String type,
            BigDecimal amount,
            Throwable ex) {

        return riskService.isAllowed(
                currency,
                type,
                amount);
    }
}
