package com.bank.account.domain;

import java.util.Objects;

/**
 * Minimal customer information required to validate account opening rules.
 *
 * @param id customer identifier
 * @param customerType personal or business classification
 */
public record CustomerProfile(String id, CustomerType customerType) {

	/**
	 * Ensures the account service received the required customer data.
	 */
	public CustomerProfile {
		Objects.requireNonNull(id, "Customer identifier is required");
		Objects.requireNonNull(customerType, "Customer type is required");
	}
}
