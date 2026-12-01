package com.nttdata.transactions_service.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.lang.reflect.Method;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RiskRemoteClientTest {

    @Mock
    private WebClient webClient;

    @Mock
    private RiskService riskService;

    @InjectMocks
    private RiskRemoteClient riskRemoteClient;

    @Test
    void shouldExecuteFallback() throws Exception {

        when(riskService.isAllowed(
                "PEN",
                "DEBIT",
                new BigDecimal("100")))
                .thenReturn(Mono.just(true));

        Method fallback =
                RiskRemoteClient.class.getDeclaredMethod(
                        "fallback",
                        String.class,
                        String.class,
                        BigDecimal.class,
                        Throwable.class);

        fallback.setAccessible(true);

        Mono<Boolean> result =
                (Mono<Boolean>) fallback.invoke(
                        riskRemoteClient,
                        "PEN",
                        "DEBIT",
                        new BigDecimal("100"),
                        new RuntimeException());

        StepVerifier.create(result)
                .expectNext(true)
                .verifyComplete();
    }
}