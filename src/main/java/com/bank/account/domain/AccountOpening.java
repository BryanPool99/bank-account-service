package com.bank.account.domain;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/**
 * Captures the data needed to open a bank account.
 *
 * @param customerId owner customer identifier
 * @param accountType account product type
 * @param balance opening balance
 * @param maintenanceFee monthly maintenance fee when applicable
 * @param monthlyMovementLimit savings account monthly movement limit
 * @param allowedDayOfMonth fixed-term account operation day
 * @param holders account holders
 * @param authorizedSigners people authorized to sign
 */
public record AccountOpening(
		String customerId,
		AccountType accountType,
		BigDecimal balance,
		BigDecimal maintenanceFee,
		Integer monthlyMovementLimit,
		Integer allowedDayOfMonth,
		List<PersonInfo> holders,
		List<PersonInfo> authorizedSigners) {

	/**
	 * Validates required opening values and defensively copies associated people.
	 */
	public AccountOpening {
		Objects.requireNonNull(customerId, "Customer identifier is required");
		Objects.requireNonNull(accountType, "Account type is required");
		Objects.requireNonNull(balance, "Opening balance is required");
		holders = holders == null ? List.of() : List.copyOf(holders);
		authorizedSigners = authorizedSigners == null ? List.of() : List.copyOf(authorizedSigners);
		if (customerId.isBlank()) {
			throw new IllegalArgumentException("Customer identifier must not be blank");
		}
	}
}
