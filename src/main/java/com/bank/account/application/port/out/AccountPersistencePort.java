package com.bank.account.application.port.out;

import com.bank.account.domain.Account;
import com.bank.account.domain.AccountType;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;

/**
 * Defines account persistence operations required by the application.
 */
public interface AccountPersistencePort {

	/**
	 * Stores an account.
	 *
	 * @param account account to persist
	 * @return the stored account
	 */
	Single<Account> save(Account account);

	/**
	 * Retrieves all stored accounts.
	 *
	 * @return stream of accounts
	 */
	Flowable<Account> findAll();

	/**
	 * Retrieves an account by identifier.
	 *
	 * @param id account identifier
	 * @return the account if present, otherwise an empty result
	 */
	Maybe<Account> findById(String id);

	/**
	 * Retrieves accounts for a customer.
	 *
	 * @param customerId customer identifier
	 * @return stream of the customer's accounts
	 */
	Flowable<Account> findByCustomerId(String customerId);

	/**
	 * Checks whether a customer already owns an account of the requested type.
	 *
	 * @param customerId customer identifier
	 * @param accountType account product type
	 * @return whether a matching account exists
	 */
	Single<Boolean> existsByCustomerIdAndAccountType(String customerId, AccountType accountType);

	/**
	 * Deletes an account by identifier.
	 *
	 * @param id account identifier
	 * @return completion signal for deletion
	 */
	Completable deleteById(String id);
}
