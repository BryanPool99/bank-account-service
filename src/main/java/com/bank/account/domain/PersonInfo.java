package com.bank.account.domain;

import java.util.Objects;

/**
 * Identifies a holder or authorized signer associated with an account.
 *
 * @param fullName person's full name
 * @param documentNumber person's identity document number
 */
public record PersonInfo(String fullName, String documentNumber) {

	/**
	 * Validates the mandatory person's identity fields.
	 */
	public PersonInfo {
		Objects.requireNonNull(fullName, "Full name is required");
		Objects.requireNonNull(documentNumber, "Document number is required");
		if (fullName.isBlank() || documentNumber.isBlank()) {
			throw new IllegalArgumentException("Full name and document number must not be blank");
		}
	}
}
