package com.bank.account.infrastructure.rest;

import com.bank.account.application.exception.AccountNotFoundException;
import com.bank.account.application.exception.AccountRuleViolationException;
import com.bank.account.application.exception.CustomerNotFoundException;
import com.bank.account.application.exception.CustomerServiceUnavailableException;
import com.bank.account.application.exception.CreditServiceUnavailableException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.reactive.resource.NoResourceFoundException;

/**
 * Converts account application errors into stable HTTP responses.
 */
@RestControllerAdvice
public class AccountExceptionHandler {

	private static final Logger log = LoggerFactory.getLogger(AccountExceptionHandler.class);

	/**
	 * Translates missing accounts or customers into HTTP 404.
	 *
	 * @param exception missing-resource exception
	 * @return empty HTTP 404 response
	 */
	@ExceptionHandler({AccountNotFoundException.class, CustomerNotFoundException.class})
	public ResponseEntity<Void> handleNotFound(RuntimeException exception) {
		log.warn("Account request rejected: resource not found");
		return ResponseEntity.notFound().build();
	}

	/**
	 * Translates business rule violations into HTTP 422.
	 *
	 * @param exception violated account rule
	 * @return empty HTTP 422 response
	 */
	@ExceptionHandler(AccountRuleViolationException.class)
	public ResponseEntity<Void> handleRuleViolation(AccountRuleViolationException exception) {
		log.warn("Account request rejected: business rule violation");
		return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).build();
	}

	/**
	 * Translates invalid account data into HTTP 422.
	 *
	 * @param exception invalid domain value
	 * @return empty HTTP 422 response
	 */
	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<Void> handleInvalidAccount(IllegalArgumentException exception) {
		log.warn("Account request rejected: invalid account data");
		return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).build();
	}

	/**
	 * Signals that customer validation could not be completed.
	 *
	 * @param exception downstream customer service failure
	 * @return empty HTTP 503 response
	 */
	@ExceptionHandler(CustomerServiceUnavailableException.class)
	public ResponseEntity<Void> handleCustomerServiceUnavailable(CustomerServiceUnavailableException exception) {
		log.error("Unable to validate customer with customer-service", exception);
		return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
	}

	@ExceptionHandler(CreditServiceUnavailableException.class)
	public ResponseEntity<Void> handleCreditServiceUnavailable(CreditServiceUnavailableException exception) {
		log.error("Unable to validate credit card with credit-service", exception);
		return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
	}

	/**
	 * Returns HTTP 404 when no controller or static resource matches the request.
	 *
	 * @param exception missing resource exception
	 * @return empty HTTP 404 response
	 */
	@ExceptionHandler(NoResourceFoundException.class)
	public ResponseEntity<Void> handleNoResourceFound(NoResourceFoundException exception) {
		log.warn("Account request rejected: endpoint not found");
		return ResponseEntity.notFound().build();
	}

	/**
	 * Logs unexpected failures and returns a generic HTTP 500 response.
	 *
	 * @param exception unexpected request failure
	 * @return empty HTTP 500 response
	 */
	@ExceptionHandler(Exception.class)
	public ResponseEntity<Void> handleUnexpected(Exception exception) {
		log.error("Unexpected error while handling account request", exception);
		return ResponseEntity.internalServerError().build();
	}
}
