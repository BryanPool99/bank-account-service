package com.bank.account.application.model;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Result of a debit card purchase.
 *
 * @param movementId movement identifier
 * @param cardId debit card identifier
 * @param accountId account identifier
 * @param approved whether the purchase was charged
 * @param balance account balance after processing
 * @param reason rejection reason, or a success marker
 * @param occurredAt processing timestamp
 */
public record PurchaseOutcome(
		String movementId,
		String cardId,
		String accountId,
		boolean approved,
		BigDecimal balance,
		String reason,
		Instant occurredAt) {
}
