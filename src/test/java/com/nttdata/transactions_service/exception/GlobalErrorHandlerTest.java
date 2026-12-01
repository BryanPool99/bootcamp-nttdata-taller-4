package com.nttdata.transactions_service.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import reactor.test.StepVerifier;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;


class GlobalErrorHandlerTest {

    private final GlobalErrorHandler handler = new GlobalErrorHandler();

    @Test
    void shouldHandleBusinessException() {

        BusinessException ex =
                new BusinessException("risk_rejected");

        StepVerifier.create(handler.handleBiz(ex))
                .assertNext(response -> {

                    assert response.getStatusCode() == HttpStatus.BAD_REQUEST;

                    Map<String, Object> body = response.getBody();

                    assert body != null;
                    assert "risk_rejected".equals(body.get("error"));
                })
                .verifyComplete();
    }

    @Test
    void shouldHandleGenericException() {

        Exception ex =
                new RuntimeException("unexpected");

        StepVerifier.create(handler.handleGen(ex))
                .assertNext(response -> {

                    assert response.getStatusCode() ==
                            HttpStatus.INTERNAL_SERVER_ERROR;

                    Map<String, Object> body = response.getBody();

                    assert body != null;
                    assert "internal_error".equals(body.get("error"));
                })
                .verifyComplete();
    }
}