package com.nttdata.transactions_service.service;

import com.nttdata.transactions_service.config.LogContext;
import com.nttdata.transactions_service.exception.BusinessException;
import com.nttdata.transactions_service.model.dto.CreateTxRequest;
import com.nttdata.transactions_service.model.entity.Account;
import com.nttdata.transactions_service.model.entity.Transaction;
import com.nttdata.transactions_service.repository.AccountRepository;
import com.nttdata.transactions_service.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;
import reactor.test.StepVerifier;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {
    @Mock
    private AccountRepository accountRepo;

    @Mock
    private TransactionRepository txRepo;

    @Mock
    private RiskRemoteClient riskRemoteClient;

    @Mock
    private LogContext logContext;

    private Sinks.Many<Transaction> sink;

    private TransactionService service;

    @BeforeEach
    void setUp() {

        sink = Sinks.many().multicast().onBackpressureBuffer();

        service = new TransactionService(
                accountRepo,
                txRepo,
                null,
                sink,
                riskRemoteClient,
                logContext
        );

        when(logContext.withMdc(any()))
                .thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void shouldThrowAccountNotFound() {

        CreateTxRequest request = new CreateTxRequest();
        request.setAccountNumber("999");

        when(accountRepo.findByNumber("999"))
                .thenReturn(Mono.empty());

        StepVerifier.create(service.create(request))
                .expectError(BusinessException.class)
                .verify();
    }

    @Test
    void shouldRejectRisk() {

        Account account = Account.builder()
                .id("1")
                .currency("PEN")
                .balance(new BigDecimal("5000"))
                .build();

        CreateTxRequest request = new CreateTxRequest();

        request.setAccountNumber("001");
        request.setType("DEBIT");
        request.setAmount(new BigDecimal("2000"));

        when(accountRepo.findByNumber("001"))
                .thenReturn(Mono.just(account));

        when(riskRemoteClient.isAllowed(
                anyString(),
                anyString(),
                any()))
                .thenReturn(Mono.just(false));

        StepVerifier.create(service.create(request))
                .expectError(BusinessException.class)
                .verify();
    }

    @Test
    void shouldRejectInsufficientFunds() {

        Account account = Account.builder()
                .id("1")
                .currency("PEN")
                .balance(new BigDecimal("500"))
                .build();

        CreateTxRequest request = new CreateTxRequest();
        request.setAccountNumber("001");
        request.setType("DEBIT");
        request.setAmount(new BigDecimal("1000"));

        when(accountRepo.findByNumber("001"))
                .thenReturn(Mono.just(account));

        when(riskRemoteClient.isAllowed(
                anyString(),
                anyString(),
                any()))
                .thenReturn(Mono.just(true));

        StepVerifier.create(service.create(request))
                .expectError(BusinessException.class)
                .verify();
    }

    @Test
    void shouldCreateDebitTransaction() {

        Account account = Account.builder()
                .id("1")
                .currency("PEN")
                .balance(new BigDecimal("1000"))
                .build();

        CreateTxRequest request = new CreateTxRequest();
        request.setAccountNumber("001");
        request.setType("DEBIT");
        request.setAmount(new BigDecimal("100"));

        Transaction transaction = Transaction.builder()
                .accountId("1")
                .type("DEBIT")
                .amount(new BigDecimal("100"))
                .status("OK")
                .build();

        when(accountRepo.findByNumber("001"))
                .thenReturn(Mono.just(account));

        when(riskRemoteClient.isAllowed(
                anyString(),
                anyString(),
                any()))
                .thenReturn(Mono.just(true));

        when(accountRepo.save(any(Account.class)))
                .thenReturn(Mono.just(account));

        when(txRepo.save(any(Transaction.class)))
                .thenReturn(Mono.just(transaction));

        StepVerifier.create(service.create(request))
                .expectNextMatches(tx ->
                        tx.getStatus().equals("OK"))
                .verifyComplete();
    }

    @Test
    void shouldCreateCreditTransaction() {

        Account account = Account.builder()
                .id("1")
                .currency("PEN")
                .balance(new BigDecimal("1000"))
                .build();

        CreateTxRequest request = new CreateTxRequest();
        request.setAccountNumber("001");
        request.setType("CREDIT");
        request.setAmount(new BigDecimal("200"));

        Transaction transaction = Transaction.builder()
                .accountId("1")
                .type("CREDIT")
                .amount(new BigDecimal("200"))
                .status("OK")
                .build();

        when(accountRepo.findByNumber("001"))
                .thenReturn(Mono.just(account));

        when(riskRemoteClient.isAllowed(
                anyString(),
                anyString(),
                any()))
                .thenReturn(Mono.just(true));

        when(accountRepo.save(any(Account.class)))
                .thenReturn(Mono.just(account));

        when(txRepo.save(any(Transaction.class)))
                .thenReturn(Mono.just(transaction));

        StepVerifier.create(service.create(request))
                .expectNextMatches(tx ->
                        tx.getStatus().equals("OK"))
                .verifyComplete();
    }
}