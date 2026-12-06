package com.bank.account.application.exception;

/**
 * Signals that an account references a customer absent from customer-service.
 */
public class CustomerNotFoundException extends RuntimeException {

	/**
	 * Creates the exception for a missing customer.
	 *
	 * @param customerId customer identifier that could not be found
	 */
	public CustomerNotFoundException(String customerId) {
		super("Customer not found: " + customerId);
	}
}
