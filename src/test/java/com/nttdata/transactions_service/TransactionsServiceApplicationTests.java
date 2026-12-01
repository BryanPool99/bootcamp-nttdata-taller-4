package com.nttdata.transactions_service;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

@SpringBootTest
class TransactionsServiceApplicationTests {

	@Test
	void contextLoads() {
	}

	@Test
	void shouldRunMainMethod() {

		assertDoesNotThrow(() ->
				TransactionsServiceApplication.main(
						new String[]{}));
	}
}
