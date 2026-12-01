package com.nttdata.transactions_service.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.Duration;

@RestController
@RequestMapping("/mock-risk")
public class MockRiskController {

    @GetMapping("/allowed")
    public Mono<Boolean> allowed(
            @RequestParam String currency,
            @RequestParam String type,
            @RequestParam BigDecimal amount) {

        if (amount.intValue() == 999) {
            return Mono.delay(Duration.ofSeconds(4))
                    .thenReturn(true);
        }

        if (amount.intValue() == 888) {
            return Mono.error(
                    new RuntimeException("remote risk failure"));
        }

        return Mono.just(
                !"DEBIT".equals(type) ||
                        amount.compareTo(new BigDecimal("1500")) <= 0
        );
    }
}
