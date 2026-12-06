package com.bank.account.application.exception;

/**
 * Signals that an account operation violates a business rule.
 */
public class AccountRuleViolationException extends RuntimeException {

	/**
	 * Creates a business-rule exception with a safe explanatory message.
	 *
	 * @param message reason the requested operation is not allowed
	 */
	public AccountRuleViolationException(String message) {
		super(message);
	}
}
