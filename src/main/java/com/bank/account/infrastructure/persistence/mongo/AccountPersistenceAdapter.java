package com.bank.account.infrastructure.persistence.mongo;

import com.bank.account.application.port.out.AccountPersistencePort;
import com.bank.account.domain.Account;
import com.bank.account.domain.AccountType;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * Implements account persistence operations with reactive MongoDB.
 */
@Repository
@RequiredArgsConstructor
public class AccountPersistenceAdapter implements AccountPersistencePort {

	private final AccountMongoRepository repository;

	private final AccountDocumentMapper mapper;

	/**
	 * Stores an account and maps it back to the domain representation.
	 *
	 * @param account account to persist
	 * @return persisted account
	 */
	@Override
	public Single<Account> save(Account account) {
		return Single.fromPublisher(repository.save(mapper.toDocument(account)).map(mapper::toDomain));
	}

	/**
	 * Streams all accounts from MongoDB.
	 *
	 * @return stream of accounts
	 */
	@Override
	public Flowable<Account> findAll() {
		return Flowable.fromPublisher(repository.findAll().map(mapper::toDomain));
	}

	/**
	 * Finds an account by identifier.
	 *
	 * @param id account identifier
	 * @return account if present, otherwise an empty result
	 */
	@Override
	public Maybe<Account> findById(String id) {
		return Maybe.fromPublisher(repository.findById(id).map(mapper::toDomain));
	}

	/**
	 * Streams accounts for the specified customer.
	 *
	 * @param customerId customer identifier
	 * @return stream of matching accounts
	 */
	@Override
	public Flowable<Account> findByCustomerId(String customerId) {
		return Flowable.fromPublisher(repository.findByCustomerId(customerId).map(mapper::toDomain));
	}

	/**
	 * Checks for an existing account of a given customer and type.
	 *
	 * @param customerId customer identifier
	 * @param accountType account product type
	 * @return whether a matching account exists
	 */
	@Override
	public Single<Boolean> existsByCustomerIdAndAccountType(String customerId, AccountType accountType) {
		return Single.fromPublisher(repository.existsByCustomerIdAndAccountType(customerId, accountType));
	}

	/**
	 * Deletes an account by identifier.
	 *
	 * @param id account identifier
	 * @return completion signal
	 */
	@Override
	public Completable deleteById(String id) {
		return Completable.fromPublisher(repository.deleteById(id));
	}
}
