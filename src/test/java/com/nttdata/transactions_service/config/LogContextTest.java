package com.nttdata.transactions_service.config;

import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.junit.jupiter.api.Assertions.*;

class LogContextTest {
    @Test
    void shouldApplyContextWithCorrelationId() {

        LogContext logContext = new LogContext();

        StepVerifier.create(
                        logContext.withMdc(
                                        Mono.just("OK"))
                                .contextWrite(
                                        ctx -> ctx.put(
                                                "corrId",
                                                "TEST-123")))
                .expectNext("OK")
                .verifyComplete();
    }

    @Test
    void shouldApplyDefaultContextWhenCorrelationIdDoesNotExist() {

        LogContext logContext = new LogContext();

        StepVerifier.create(
                        logContext.withMdc(
                                Mono.just("OK")))
                .expectNext("OK")
                .verifyComplete();
    }
}