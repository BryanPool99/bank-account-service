package com.bank.account.domain;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/**
 * Represents a bank account and enforces product-specific invariants.
 *
 * @param id persistence identifier
 * @param customerId owning customer identifier
 * @param accountNumber generated account number
 * @param accountType account product type
 * @param balance current account balance
 * @param maintenanceFee monthly fee, zero for fee-free products
 * @param monthlyMovementLimit savings account monthly movement limit
 * @param allowedDayOfMonth fixed-term account operation day
 * @param holders account holders
 * @param authorizedSigners people authorized to sign
 */
public record Account(
		String id,
		String customerId,
		String accountNumber,
		AccountType accountType,
		BigDecimal balance,
		BigDecimal maintenanceFee,
		Integer monthlyMovementLimit,
		Integer allowedDayOfMonth,
		List<PersonInfo> holders,
		List<PersonInfo> authorizedSigners) {

	/**
	 * Validates account invariants and defensively copies associated people.
	 */
	public Account {
		Objects.requireNonNull(customerId, "Customer identifier is required");
		Objects.requireNonNull(accountNumber, "Account number is required");
		Objects.requireNonNull(accountType, "Account type is required");
		Objects.requireNonNull(balance, "Account balance is required");
		Objects.requireNonNull(maintenanceFee, "Maintenance fee is required");
		holders = holders == null ? List.of() : List.copyOf(holders);
		authorizedSigners = authorizedSigners == null ? List.of() : List.copyOf(authorizedSigners);
		if (balance.signum() < 0) {
			throw new IllegalArgumentException("Account balance must not be negative");
		}
		if (maintenanceFee.signum() < 0) {
			throw new IllegalArgumentException("Maintenance fee must not be negative");
		}
		validateProductSettings(accountType, maintenanceFee, monthlyMovementLimit, allowedDayOfMonth);
	}

	/**
	 * Creates a new account using its generated account number.
	 *
	 * @param opening account opening data
	 * @param accountNumber generated account number
	 * @return validated account without a persistence identifier
	 */
	public static Account open(AccountOpening opening, String accountNumber) {
		Objects.requireNonNull(opening, "Account opening data is required");
		BigDecimal fee = opening.maintenanceFee();
		if (opening.accountType() != AccountType.CHECKING) {
			if (fee != null && fee.signum() != 0) {
				throw new IllegalArgumentException("Savings and fixed-term accounts do not have a maintenance fee");
			}
			fee = BigDecimal.ZERO;
		}
		return new Account(
				null,
				opening.customerId(),
				accountNumber,
				opening.accountType(),
				opening.balance(),
				fee,
				opening.monthlyMovementLimit(),
				opening.allowedDayOfMonth(),
				opening.holders(),
				opening.authorizedSigners());
	}

	/**
	 * Returns a new account with the supplied non-null update fields applied.
	 *
	 * @param update partial account changes
	 * @return updated account
	 */
	public Account apply(AccountUpdate update) {
		Objects.requireNonNull(update, "Account update is required");
		return new Account(
				id,
				customerId,
				accountNumber,
				accountType,
				update.balance() == null ? balance : update.balance(),
				update.maintenanceFee() == null ? maintenanceFee : update.maintenanceFee(),
				update.monthlyMovementLimit() == null ? monthlyMovementLimit : update.monthlyMovementLimit(),
				update.allowedDayOfMonth() == null ? allowedDayOfMonth : update.allowedDayOfMonth(),
				update.holders() == null ? holders : update.holders(),
				update.authorizedSigners() == null ? authorizedSigners : update.authorizedSigners());
	}

	/**
	 * Enforces fee and operation-limit requirements for each account product.
	 *
	 * @param accountType account product type
	 * @param maintenanceFee monthly maintenance fee
	 * @param monthlyMovementLimit savings movement limit
	 * @param allowedDayOfMonth fixed-term operation day
	 */
	private static void validateProductSettings(
			AccountType accountType,
			BigDecimal maintenanceFee,
			Integer monthlyMovementLimit,
			Integer allowedDayOfMonth) {
		switch (accountType) {
			case SAVINGS -> {
				if (maintenanceFee.signum() != 0) {
					throw new IllegalArgumentException("Savings accounts must not have a maintenance fee");
				}
				if (monthlyMovementLimit == null || monthlyMovementLimit < 1) {
					throw new IllegalArgumentException("Savings accounts require a positive monthly movement limit");
				}
				if (allowedDayOfMonth != null) {
					throw new IllegalArgumentException("Savings accounts do not have a fixed operation day");
				}
			}
			case CHECKING -> {
				if (maintenanceFee.signum() <= 0) {
					throw new IllegalArgumentException("Checking accounts require a positive maintenance fee");
				}
				if (monthlyMovementLimit != null || allowedDayOfMonth != null) {
					throw new IllegalArgumentException("Checking accounts do not have movement or day limits");
				}
			}
			case FIXED_TERM -> {
				if (maintenanceFee.signum() != 0) {
					throw new IllegalArgumentException("Fixed-term accounts must not have a maintenance fee");
				}
				if (monthlyMovementLimit != null) {
					throw new IllegalArgumentException("Fixed-term accounts do not have a monthly movement limit");
				}
				if (allowedDayOfMonth == null || allowedDayOfMonth < 1 || allowedDayOfMonth > 31) {
					throw new IllegalArgumentException("Fixed-term accounts require an operation day from 1 to 31");
				}
			}
		}
	}
}
