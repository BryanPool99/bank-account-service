package com.bank.account.application.port.in;

import com.bank.account.application.model.DebitCardPurchaseCommand;
import com.bank.account.application.model.PurchaseOutcome;
import io.reactivex.rxjava3.core.Single;

/**
 * Processes debit card purchases against bank accounts.
 */
public interface DebitPurchaseUseCase {

	/**
	 * Debits the purchase amount from the linked account, idempotently.
	 *
	 * @param command purchase command
	 * @return purchase outcome
	 */
	Single<PurchaseOutcome> process(DebitCardPurchaseCommand command);
}
