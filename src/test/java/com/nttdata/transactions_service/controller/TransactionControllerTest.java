package com.nttdata.transactions_service.controller;

import com.nttdata.transactions_service.model.dto.CreateTxRequest;
import com.nttdata.transactions_service.model.entity.Transaction;
import com.nttdata.transactions_service.service.TransactionService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.codec.ServerSentEvent;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
@ExtendWith(MockitoExtension.class)
class TransactionControllerTest {
    @Mock
    private TransactionService service;

    @InjectMocks
    private TransactionController controller;

    @Test
    void shouldCreateTransaction() {

        CreateTxRequest request = new CreateTxRequest();

        Transaction transaction = Transaction.builder()
                .status("OK")
                .build();

        when(service.create(any()))
                .thenReturn(Mono.just(transaction));

        StepVerifier.create(controller.create(request))
                .expectNextMatches(response ->
                        response.getStatusCode().is2xxSuccessful()
                                && response.getBody() != null)
                .verifyComplete();
    }

    @Test
    void shouldListTransactions() {

        Transaction tx1 = Transaction.builder().build();
        Transaction tx2 = Transaction.builder().build();

        when(service.byAccount("001"))
                .thenReturn(Flux.just(tx1, tx2));

        StepVerifier.create(
                        controller.list("001"))
                .expectNextCount(2)
                .verifyComplete();
    }

    @Test
    void shouldStreamTransactions() {

        Transaction transaction = Transaction.builder()
                .status("OK")
                .build();

        ServerSentEvent<Transaction> event =
                ServerSentEvent.builder(transaction)
                        .event("transaction")
                        .build();

        when(service.stream())
                .thenReturn(Flux.just(event));

        StepVerifier.create(controller.stream())
                .expectNextCount(1)
                .verifyComplete();
    }
}