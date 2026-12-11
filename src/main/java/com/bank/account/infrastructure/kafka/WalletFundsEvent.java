package com.bank.account.infrastructure.kafka;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Wallet funds event emitted by the Yanki service.
 *
 * @param requestId idempotency identifier
 * @param walletId wallet identifier
 * @param accountId linked account identifier
 * @param operation {@code LOAD} or {@code WITHDRAW}
 * @param amount amount to move
 * @param occurredAt request timestamp
 */
public record WalletFundsEvent(
		String requestId,
		String walletId,
		String accountId,
		String operation,
		BigDecimal amount,
		Instant occurredAt) {
}
