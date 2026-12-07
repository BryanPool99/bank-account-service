package com.bank.account.infrastructure.customer;

import com.bank.account.application.exception.CustomerNotFoundException;
import com.bank.account.application.exception.CustomerServiceUnavailableException;
import com.bank.account.application.port.out.CustomerLookupPort;
import com.bank.account.domain.CustomerProfile;
import io.reactivex.rxjava3.core.Single;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.reactor.circuitbreaker.operator.CircuitBreakerOperator;
import java.time.Duration;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

/**
 * Looks up customers through the customer-service REST API.
 */
@Component
public class CustomerWebClientAdapter implements CustomerLookupPort {

	private final CircuitBreaker circuitBreaker = CircuitBreaker.ofDefaults("account-customer-service");

	private final WebClient webClient;

	/**
	 * Creates a WebClient using the URL supplied by the Config Server.
	 *
	 * @param builder Spring-managed WebClient builder
	 * @param customerServiceUrl customer-service API base URL
	 */
	public CustomerWebClientAdapter(
			@LoadBalanced WebClient.Builder builder,
			@Value("${services.customer.url}") String customerServiceUrl) {
		this.webClient = builder.baseUrl(customerServiceUrl).build();
	}

	/**
	 * Retrieves a customer and maps downstream failures to application errors.
	 *
	 * @param customerId customer identifier
	 * @return minimal customer profile
	 */
	@Override
	public Single<CustomerProfile> findById(String customerId) {
		Mono<CustomerProfile> profile = webClient.get()
				.uri("/{customerId}", customerId)
				.retrieve()
				.onStatus(status -> status.value() == 404,
						response -> Mono.error(new CustomerNotFoundException(customerId)))
				.onStatus(HttpStatusCode::isError,
						response -> response.createException().map(CustomerServiceUnavailableException::new))
				.bodyToMono(CustomerServiceResponse.class)
				.map(response -> new CustomerProfile(response.id(), response.customerType(), response.profile()))
				.timeout(Duration.ofSeconds(2))
				.transformDeferred(CircuitBreakerOperator.of(circuitBreaker))
				.onErrorMap(this::mapUnexpectedFailure);
		return Single.fromPublisher(profile);
	}

	private Throwable mapUnexpectedFailure(Throwable failure) {
		if (failure instanceof CustomerNotFoundException
				|| failure instanceof CustomerServiceUnavailableException) {
			return failure;
		}
		return new CustomerServiceUnavailableException(failure);
	}
}
