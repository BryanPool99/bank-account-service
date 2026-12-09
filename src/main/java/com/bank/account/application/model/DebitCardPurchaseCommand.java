package com.bank.account.application.model;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Command requesting the debit of an account for a card purchase.
 *
 * @param movementId unique movement identifier used for idempotency
 * @param cardId debit card identifier
 * @param accountId account to debit
 * @param amount purchase amount
 * @param merchant merchant name
 * @param occurredAt purchase timestamp
 */
public record DebitCardPurchaseCommand(
		String movementId,
		String cardId,
		String accountId,
		BigDecimal amount,
		String merchant,
		Instant occurredAt) {
}
