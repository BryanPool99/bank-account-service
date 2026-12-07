package com.bank.account.application.exception;

/**
 * Indicates that the credit service could not validate a customer's credit card.
 */
public class CreditServiceUnavailableException extends RuntimeException {

	public CreditServiceUnavailableException(String message) {
		super(message);
	}

	public CreditServiceUnavailableException(Throwable cause) {
		super("Unable to validate credit card with credit-service", cause);
	}
}
