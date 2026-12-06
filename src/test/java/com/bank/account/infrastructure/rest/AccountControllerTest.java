package com.bank.account.infrastructure.rest;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.bank.account.application.exception.AccountRuleViolationException;
import com.bank.account.application.port.in.AccountUseCase;
import com.bank.account.domain.Account;
import com.bank.account.domain.AccountType;
import com.bank.account.domain.PersonInfo;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Single;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webflux.test.autoconfigure.WebFluxTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;

/**
 * Verifies the OpenAPI-backed account routes and HTTP responses.
 */
@WebFluxTest(
		controllers = AccountController.class,
		properties = "spring.cloud.config.enabled=false")
@Import({AccountRestMapper.class, AccountExceptionHandler.class})
class AccountControllerTest {

	@Autowired
	private WebTestClient webTestClient;

	@MockitoBean
	private AccountUseCase accountUseCase;

	/**
	 * Verifies account opening returns the generated API response.
	 */
	@Test
	void createAccountUsesOpenApiRouteAndReturnsCreatedResponse() {
		when(accountUseCase.create(any())).thenReturn(Single.just(account()));

		webTestClient.post()
				.uri("/api/v1/accounts")
				.contentType(MediaType.APPLICATION_JSON)
				.bodyValue("""
						{
						  "customerId": "customer-1",
						  "accountType": "SAVINGS",
						  "balance": 100.00,
						  "monthlyMovementLimit": 5
						}
						""")
				.exchange()
				.expectStatus().isCreated()
				.expectBody()
				.jsonPath("$.id").isEqualTo("account-1")
				.jsonPath("$.accountType").isEqualTo("SAVINGS")
				.jsonPath("$.accountNumber").isEqualTo("12345678901234567890123456789012");
	}

	/**
	 * Verifies the customer account route returns the mapped account list.
	 */
	@Test
	void getAccountsByCustomerReturnsAccountList() {
		when(accountUseCase.findByCustomerId("customer-1")).thenReturn(Flowable.just(account()));

		webTestClient.get()
				.uri("/api/v1/accounts/customer/customer-1")
				.exchange()
				.expectStatus().isOk()
				.expectBody()
				.jsonPath("$[0].customerId").isEqualTo("customer-1")
				.jsonPath("$[0].balance").isEqualTo(100.00);
	}

	/**
	 * Verifies unmapped routes remain HTTP 404 responses.
	 */
	@Test
	void unknownRouteReturnsNotFound() {
		webTestClient.get()
				.uri("/api/v1/nonexistent")
				.exchange()
				.expectStatus().isNotFound();
	}

	/**
	 * Verifies business rule violations return HTTP 422.
	 */
	@Test
	void createAccountReturnsUnprocessableEntityForRuleViolation() {
		when(accountUseCase.create(any()))
				.thenReturn(Single.error(new AccountRuleViolationException("invalid account")));

		webTestClient.post()
				.uri("/api/v1/accounts")
				.contentType(MediaType.APPLICATION_JSON)
				.bodyValue("""
						{
						  "customerId": "customer-1",
						  "accountType": "SAVINGS",
						  "balance": 100.00,
						  "monthlyMovementLimit": 5
						}
						""")
				.exchange()
						.expectStatus().value(status -> assertEquals(422, status));
	}

	/**
	 * Supplies a representative account response for controller tests.
	 *
	 * @return valid savings account
	 */
	private Account account() {
		return new Account(
				"account-1",
				"customer-1",
				"12345678901234567890123456789012",
				AccountType.SAVINGS,
				new BigDecimal("100.00"),
				BigDecimal.ZERO,
				5,
				null,
				List.of(new PersonInfo("Jane Doe", "12345678")),
				List.of());
	}
}
