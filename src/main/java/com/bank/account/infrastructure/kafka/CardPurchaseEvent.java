package com.bank.account.infrastructure.kafka;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Purchase event emitted by the debit card service.
 *
 * @param movementId unique movement identifier
 * @param cardId debit card identifier
 * @param accountId linked account identifier
 * @param customerId owning customer identifier
 * @param amount purchase amount
 * @param merchant merchant name
 * @param occurredAt purchase timestamp
 */
public record CardPurchaseEvent(
		String movementId,
		String cardId,
		String accountId,
		String customerId,
		BigDecimal amount,
		String merchant,
		Instant occurredAt) {
}
