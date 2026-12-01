package com.nttdata.transactions_service.service;

import com.nttdata.transactions_service.model.entity.RiskRule;
import com.nttdata.transactions_service.repository.RiskRuleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RiskServiceTest {
    @Mock
    private RiskRuleRepository riskRepo;

    @InjectMocks
    private RiskService riskService;

    @Test
    void shouldAllowDebitWhenAmountIsLowerThanRule() {

        RiskRule rule = RiskRule.builder()
                .currency("PEN")
                .maxDebitPerTx(new BigDecimal("1500"))
                .build();

        when(riskRepo.findFirstByCurrency("PEN"))
                .thenReturn(Optional.of(rule));

        StepVerifier.create(
                        riskService.isAllowed(
                                "PEN",
                                "DEBIT",
                                new BigDecimal("1000")))
                .expectNext(true)
                .verifyComplete();
    }

    @Test
    void shouldRejectDebitWhenAmountExceedsRule() {

        RiskRule rule = RiskRule.builder()
                .currency("PEN")
                .maxDebitPerTx(new BigDecimal("1500"))
                .build();

        when(riskRepo.findFirstByCurrency("PEN"))
                .thenReturn(Optional.of(rule));

        StepVerifier.create(
                        riskService.isAllowed(
                                "PEN",
                                "DEBIT",
                                new BigDecimal("2000")))
                .expectNext(false)
                .verifyComplete();
    }

    @Test
    void shouldAllowCreditTransaction() {

        RiskRule rule = RiskRule.builder()
                .currency("PEN")
                .maxDebitPerTx(new BigDecimal("1500"))
                .build();

        when(riskRepo.findFirstByCurrency("PEN"))
                .thenReturn(Optional.of(rule));

        StepVerifier.create(
                        riskService.isAllowed(
                                "PEN",
                                "CREDIT",
                                new BigDecimal("999999")))
                .expectNext(true)
                .verifyComplete();
    }

    @Test
    void shouldRejectDebitWhenRuleNotExists() {

        when(riskRepo.findFirstByCurrency("USD"))
                .thenReturn(Optional.empty());

        StepVerifier.create(
                        riskService.isAllowed(
                                "USD",
                                "DEBIT",
                                new BigDecimal("100")))
                .expectNext(false)
                .verifyComplete();
    }

    @Test
    void shouldAllowCreditWhenRuleNotExists() {

        when(riskRepo.findFirstByCurrency("USD"))
                .thenReturn(Optional.empty());

        StepVerifier.create(
                        riskService.isAllowed(
                                "USD",
                                "CREDIT",
                                new BigDecimal("100")))
                .expectNext(true)
                .verifyComplete();
    }
}