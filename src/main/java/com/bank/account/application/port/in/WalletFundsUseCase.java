package com.bank.account.application.port.in;

import com.bank.account.application.model.WalletFundsCommand;
import com.bank.account.application.model.WalletFundsOutcome;
import io.reactivex.rxjava3.core.Single;

/**
 * Processes Yanki wallet funds movements against their linked bank account.
 */
public interface WalletFundsUseCase {

	/**
	 * Credits or debits the linked account, idempotently.
	 *
	 * @param command wallet funds command
	 * @return wallet funds outcome
	 */
	Single<WalletFundsOutcome> process(WalletFundsCommand command);
}
