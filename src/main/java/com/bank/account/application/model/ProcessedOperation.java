package com.bank.account.application.model;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Outcome of a debit operation processed by the account service.
 *
 * @param operationId idempotency identifier
 * @param type operation type
 * @param approved whether the operation was applied
 * @param balance resulting account balance
 * @param reason rejection reason, or a success marker
 * @param occurredAt operation timestamp
 */
public record ProcessedOperation(
		String operationId,
		String type,
		boolean approved,
		BigDecimal balance,
		String reason,
		Instant occurredAt) {
}
