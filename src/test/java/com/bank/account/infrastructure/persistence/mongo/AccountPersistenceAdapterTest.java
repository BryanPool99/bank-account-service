package com.bank.account.infrastructure.persistence.mongo;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.bank.account.domain.Account;
import com.bank.account.domain.AccountType;
import com.bank.account.domain.PersonInfo;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Verifies mapping and RxJava bridging at the MongoDB adapter boundary.
 */
class AccountPersistenceAdapterTest {

	private AccountMongoRepository repository;

	private AccountPersistenceAdapter adapter;

	/**
	 * Creates repository test doubles and the adapter before each test.
	 */
	@BeforeEach
	void setUp() {
		repository = mock(AccountMongoRepository.class);
		adapter = new AccountPersistenceAdapter(repository, new AccountDocumentMapper());
	}

	/**
	 * Verifies MongoDB saves are returned as RxJava account values.
	 */
	@Test
	void saveBridgesMongoPublisherToRxJavaSingle() {
		when(repository.save(any(AccountDocument.class))).thenReturn(Mono.just(document()));

		adapter.save(account())
				.test()
				.assertValue(saved -> "account-1".equals(saved.id())
						&& "12345678901234567890123456789012".equals(saved.accountNumber()))
				.assertComplete()
				.assertNoErrors();
	}

	/**
	 * Verifies customer account lookups are returned as reactive streams.
	 */
	@Test
	void findByCustomerIdMapsMongoDocumentsToAccounts() {
		when(repository.findByCustomerId("customer-1")).thenReturn(Flux.just(document()));

		adapter.findByCustomerId("customer-1")
				.test()
				.assertValue(account -> "customer-1".equals(account.customerId()))
				.assertComplete()
				.assertNoErrors();
	}

	/**
	 * Supplies a representative domain account.
	 *
	 * @return savings account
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

	/**
	 * Supplies the MongoDB document returned by the repository mock.
	 *
	 * @return persisted savings account document
	 */
	private AccountDocument document() {
		return new AccountDocument(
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
