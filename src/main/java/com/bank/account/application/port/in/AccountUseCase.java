package com.bank.account.application.port.in;

import com.bank.account.domain.Account;
import com.bank.account.domain.AccountOpening;
import com.bank.account.domain.AccountUpdate;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Single;

/**
 * Defines account operations available to inbound adapters.
 */
public interface AccountUseCase {

	/**
	 * Opens a bank account after validating its customer and product rules.
	 *
	 * @param opening account opening data
	 * @return the persisted account
	 */
	Single<Account> create(AccountOpening opening);

	/**
	 * Retrieves all accounts as a reactive stream.
	 *
	 * @return stream of accounts
	 */
	Flowable<Account> findAll();

	/**
	 * Retrieves an account by its persistence identifier.
	 *
	 * @param id account identifier
	 * @return the requested account
	 */
	Single<Account> findById(String id);

	/**
	 * Retrieves accounts owned by a customer.
	 *
	 * @param customerId customer identifier
	 * @return stream of the customer's accounts
	 */
	Flowable<Account> findByCustomerId(String customerId);

	/**
	 * Applies a partial update to an account.
	 *
	 * @param id account identifier
	 * @param update account fields to update
	 * @return the updated account
	 */
	Single<Account> update(String id, AccountUpdate update);

	/**
	 * Deletes an account after verifying that it exists.
	 *
	 * @param id account identifier
	 * @return completion signal for deletion
	 */
	Completable delete(String id);
}
