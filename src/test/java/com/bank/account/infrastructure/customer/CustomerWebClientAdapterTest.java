package com.bank.account.infrastructure.customer;

import com.bank.account.application.exception.CustomerNotFoundException;
import com.bank.account.application.exception.CustomerServiceUnavailableException;
import com.bank.account.domain.CustomerType;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.ExchangeFunction;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

/**
 * Verifies customer-service response and error mapping at the HTTP adapter.
 */
class CustomerWebClientAdapterTest {

	/**
	 * Maps the remote customer type and identifier into a domain profile.
	 */
	@Test
	void findByIdMapsCustomerResponse() {
		ExchangeFunction exchangeFunction = request -> Mono.just(ClientResponse.create(HttpStatus.OK)
				.header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
				.body("{\"id\":\"customer-1\",\"customerType\":\"PERSONAL\"}")
				.build());
		CustomerWebClientAdapter adapter = new CustomerWebClientAdapter(
				WebClient.builder().exchangeFunction(exchangeFunction),
				"http://customer-service/api/v1/customers");

		adapter.findById("customer-1")
				.test()
				.assertValue(profile -> "customer-1".equals(profile.id())
						&& profile.customerType() == CustomerType.PERSONAL)
				.assertComplete()
				.assertNoErrors();
	}

	/**
	 * Converts remote HTTP 404 responses to the account application's not-found error.
	 */
	@Test
	void findByIdMapsNotFoundResponse() {
		ExchangeFunction exchangeFunction = request -> Mono.just(
				ClientResponse.create(HttpStatus.NOT_FOUND).build());
		CustomerWebClientAdapter adapter = new CustomerWebClientAdapter(
				WebClient.builder().exchangeFunction(exchangeFunction),
				"http://customer-service/api/v1/customers");

		adapter.findById("missing")
				.test()
				.assertError(CustomerNotFoundException.class);
	}

	/**
	 * Converts remote server failures to a service-unavailable error.
	 */
	@Test
	void findByIdMapsRemoteServerError() {
		ExchangeFunction exchangeFunction = request -> Mono.just(
				ClientResponse.create(HttpStatus.SERVICE_UNAVAILABLE).build());
		CustomerWebClientAdapter adapter = new CustomerWebClientAdapter(
				WebClient.builder().exchangeFunction(exchangeFunction),
				"http://customer-service/api/v1/customers");

		adapter.findById("customer-1")
				.test()
				.assertError(CustomerServiceUnavailableException.class);
	}
}
