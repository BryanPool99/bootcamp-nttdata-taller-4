package com.nttdata.transactions_service.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.test.StepVerifier;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class MockRiskControllerTest {
    @InjectMocks
    private MockRiskController controller;

    @Test
    void shouldAllowNormalDebit() {

        StepVerifier.create(
                        controller.allowed(
                                "PEN",
                                "DEBIT",
                                new BigDecimal("1000")))
                .expectNext(true)
                .verifyComplete();
    }

    @Test
    void shouldRejectDebitOverLimit() {

        StepVerifier.create(
                        controller.allowed(
                                "PEN",
                                "DEBIT",
                                new BigDecimal("2000")))
                .expectNext(false)
                .verifyComplete();
    }

    @Test
    void shouldAllowCreditTransaction() {

        StepVerifier.create(
                        controller.allowed(
                                "PEN",
                                "CREDIT",
                                new BigDecimal("999999")))
                .expectNext(true)
                .verifyComplete();
    }

    @Test
    void shouldThrowErrorFor888() {

        StepVerifier.create(
                        controller.allowed(
                                "PEN",
                                "DEBIT",
                                new BigDecimal("888")))
                .expectError(RuntimeException.class)
                .verify();
    }

    @Test
    void shouldReturnDelayedResponseFor999() {

        StepVerifier.create(
                        controller.allowed(
                                "PEN",
                                "DEBIT",
                                new BigDecimal("999")))
                .expectNext(true)
                .verifyComplete();
    }
}