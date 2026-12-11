package com.bank.account.application.port.out;

import com.bank.account.application.model.PurchaseOutcome;
import com.bank.account.application.model.WalletFundsOutcome;
import com.bank.account.domain.Account;
import java.math.BigDecimal;

/**
 * Publishes account events consumed by other microservices.
 */
public interface AccountEventPublisherPort {

	/**
	 * Publishes the balance of an account after a change.
	 *
	 * @param account updated account
	 * @param previousBalance balance before the change
	 * @param reason change reason
	 */
	void publishBalanceUpdated(Account account, BigDecimal previousBalance, String reason);

	/**
	 * Publishes the outcome of a debit card purchase.
	 *
	 * @param outcome purchase outcome
	 */
	void publishPurchaseResult(PurchaseOutcome outcome);

	/**
	 * Publishes the outcome of a Yanki wallet funds movement.
	 *
	 * @param outcome wallet funds outcome
	 */
	void publishWalletFundsResult(WalletFundsOutcome outcome);
}
