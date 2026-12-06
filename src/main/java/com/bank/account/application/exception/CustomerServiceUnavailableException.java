package com.bank.account.application.exception;

/**
 * Signals that the account service could not validate a customer remotely.
 */
public class CustomerServiceUnavailableException extends RuntimeException {

	/**
	 * Creates the exception while retaining the downstream failure as its cause.
	 *
	 * @param cause customer-service or network failure
	 */
	public CustomerServiceUnavailableException(Throwable cause) {
		super("Customer service is unavailable", cause);
	}
}
