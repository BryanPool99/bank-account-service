package com.bank.account.application.model;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Command requesting funds movement between a Yanki wallet and its linked account.
 *
 * @param requestId unique request identifier used for idempotency
 * @param walletId wallet identifier
 * @param accountId linked account identifier
 * @param operation {@code LOAD} to debit the linked account, {@code WITHDRAW} to credit it
 * @param amount amount to move
 * @param occurredAt request timestamp
 */
public record WalletFundsCommand(
		String requestId,
		String walletId,
		String accountId,
		String operation,
		BigDecimal amount,
		Instant occurredAt) {
}
