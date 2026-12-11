package com.bank.account.application.model;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Result of a Yanki wallet funds movement.
 *
 * @param requestId request identifier
 * @param walletId wallet identifier
 * @param accountId linked account identifier
 * @param operation requested operation
 * @param approved whether the account balance changed
 * @param balance account balance after processing
 * @param reason rejection reason, or a success marker
 * @param occurredAt processing timestamp
 */
public record WalletFundsOutcome(
		String requestId,
		String walletId,
		String accountId,
		String operation,
		boolean approved,
		BigDecimal balance,
		String reason,
		Instant occurredAt) {
}
