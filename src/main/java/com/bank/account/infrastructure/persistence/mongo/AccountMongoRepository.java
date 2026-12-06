package com.bank.account.infrastructure.persistence.mongo;

import com.bank.account.domain.AccountType;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Spring Data repository for reactive account document access.
 */
public interface AccountMongoRepository extends ReactiveMongoRepository<AccountDocument, String> {

	/**
	 * Finds all accounts belonging to a customer.
	 *
	 * @param customerId customer identifier
	 * @return matching account documents
	 */
	Flux<AccountDocument> findByCustomerId(String customerId);

	/**
	 * Checks whether a customer has an account of the specified type.
	 *
	 * @param customerId customer identifier
	 * @param accountType account product type
	 * @return true when a matching account exists
	 */
	Mono<Boolean> existsByCustomerIdAndAccountType(String customerId, AccountType accountType);
}
