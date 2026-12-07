package com.bank.account.infrastructure.credit;

import com.bank.account.application.exception.CreditServiceUnavailableException;
import com.bank.account.application.port.out.CreditLookupPort;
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
 * Looks up customer credit products through Credit Service.
 */
@Component
public class CreditWebClientAdapter implements CreditLookupPort {

	private final CircuitBreaker circuitBreaker = CircuitBreaker.ofDefaults("account-credit-service");

	private final WebClient webClient;

	public CreditWebClientAdapter(
			@LoadBalanced WebClient.Builder builder,
			@Value("${services.credit.url}") String serviceUrl) {
		this.webClient = builder.baseUrl(serviceUrl).build();
	}

	@Override
	public Single<Boolean> hasCreditCard(String customerId) {
		Mono<Boolean> result = webClient.get()
				.uri("/customer/{customerId}", customerId)
				.retrieve()
				.onStatus(HttpStatusCode::isError,
						response -> response.createException().map(CreditServiceUnavailableException::new))
				.bodyToFlux(CreditServiceResponse.class)
				.map(CreditServiceResponse::creditType)
				.any("CREDIT_CARD"::equals)
				.timeout(Duration.ofSeconds(2))
				.transformDeferred(CircuitBreakerOperator.of(circuitBreaker))
				.onErrorMap(failure -> failure instanceof CreditServiceUnavailableException
						? failure
						: new CreditServiceUnavailableException(failure));
		return Single.fromPublisher(result);
	}
}
