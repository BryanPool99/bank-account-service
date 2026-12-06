package com.bank.account.application.exception;

/**
 * Signals that the requested account does not exist.
 */
public class AccountNotFoundException extends RuntimeException {

	/**
	 * Creates the exception for a missing account.
	 *
	 * @param id account identifier that could not be found
	 */
	public AccountNotFoundException(String id) {
		super("Account not found: " + id);
	}
}
