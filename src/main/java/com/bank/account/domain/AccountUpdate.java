package com.bank.account.domain;

import java.math.BigDecimal;
import java.util.List;

/**
 * Holds optional account fields accepted by the partial update operation.
 *
 * @param balance replacement account balance
 * @param maintenanceFee replacement maintenance fee
 * @param monthlyMovementLimit replacement monthly movement limit
 * @param allowedDayOfMonth replacement fixed-term operation day
 * @param holders replacement account holders
 * @param authorizedSigners replacement authorized signers
 */
public record AccountUpdate(
		BigDecimal balance,
		BigDecimal maintenanceFee,
		Integer monthlyMovementLimit,
		Integer allowedDayOfMonth,
		List<PersonInfo> holders,
		List<PersonInfo> authorizedSigners) {

	/**
	 * Copies supplied lists to prevent caller mutations after the update is created.
	 */
	public AccountUpdate {
		if (holders != null) {
			holders = List.copyOf(holders);
		}
		if (authorizedSigners != null) {
			authorizedSigners = List.copyOf(authorizedSigners);
		}
	}
}
