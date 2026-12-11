package com.bank.account.application.service;

import com.bank.account.application.model.ProcessedOperation;
import com.bank.account.application.model.WalletFundsCommand;
import com.bank.account.application.model.WalletFundsOutcome;
import com.bank.account.application.port.in.WalletFundsUseCase;
import com.bank.account.application.port.out.AccountEventPublisherPort;
import com.bank.account.application.port.out.AccountPersistencePort;
import com.bank.account.application.port.out.ProcessedOperationPort;
import com.bank.account.domain.Account;
import io.reactivex.rxjava3.core.Single;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Credits or debits Yanki wallet movements against their linked account.
 */
@Service
@RequiredArgsConstructor
public class WalletFundsService implements WalletFundsUseCase {

	private static final Logger log = LoggerFactory.getLogger(WalletFundsService.class);

	private final AccountPersistencePort persistencePort;

	private final ProcessedOperationPort processedOperationPort;

	private final AccountEventPublisherPort eventPublisherPort;

	/**
	 * Applies a wallet funds movement to the linked account.
	 *
	 * @param command wallet funds command
	 * @return wallet funds outcome
	 */
	@Override
	public Single<WalletFundsOutcome> process(WalletFundsCommand command) {
		if (command == null || command.requestId() == null || command.requestId().isBlank()
				|| command.amount() == null || command.amount().signum() <= 0
				|| (!"LOAD".equalsIgnoreCase(command.operation())
						&& !"WITHDRAW".equalsIgnoreCase(command.operation()))) {
			return Single.error(new IllegalArgumentException("Request identifier, positive amount and LOAD/WITHDRAW are required"));
		}
		return processedOperationPort.findById(command.requestId())
				.map(existing -> toOutcome(existing, command))
				.switchIfEmpty(Single.defer(() -> processNew(command)))
				.doOnSuccess(eventPublisherPort::publishWalletFundsResult);
	}

	/**
	 * Processes a wallet movement that has not been seen before.
	 *
	 * @param command wallet funds command
	 * @return wallet funds outcome
	 */
	private Single<WalletFundsOutcome> processNew(WalletFundsCommand command) {
		if (command.accountId() == null || command.accountId().isBlank()) {
			return record(command, false, null, "ACCOUNT_NOT_LINKED");
		}
		return persistencePort.findById(command.accountId())
				.flatMapSingle(account -> "LOAD".equalsIgnoreCase(command.operation())
						? applyDebit(command, account)
						: applyCredit(command, account))
				.switchIfEmpty(Single.defer(() -> record(command, false, null, "ACCOUNT_NOT_FOUND")));
	}

	/**
	 * Debits the linked account when the wallet is loaded from it.
	 *
	 * @param command wallet funds command
	 * @param account current account
	 * @return wallet funds outcome
	 */
	private Single<WalletFundsOutcome> applyDebit(WalletFundsCommand command, Account account) {
		if (account.balance().compareTo(command.amount()) < 0) {
			return record(command, false, account.balance(), "INSUFFICIENT_FUNDS");
		}
		Account debited = account.debit(command.amount());
		return persistencePort.save(debited)
				.flatMap(saved -> {
					eventPublisherPort.publishBalanceUpdated(saved, account.balance(), "YANKI_LOAD");
					return record(command, true, saved.balance(), "APPROVED");
				});
	}

	/**
	 * Credits the linked account when the wallet is withdrawn into it.
	 *
	 * @param command wallet funds command
	 * @param account current account
	 * @return wallet funds outcome
	 */
	private Single<WalletFundsOutcome> applyCredit(WalletFundsCommand command, Account account) {
		Account credited = account.credit(command.amount());
		return persistencePort.save(credited)
				.flatMap(saved -> {
					eventPublisherPort.publishBalanceUpdated(saved, account.balance(), "YANKI_WITHDRAW");
					return record(command, true, saved.balance(), "APPROVED");
				});
	}

	/**
	 * Stores and maps the outcome of a wallet movement.
	 *
	 * @param command wallet funds command
	 * @param approved whether it was applied
	 * @param balance resulting balance
	 * @param reason outcome reason
	 * @return stored outcome
	 */
	private Single<WalletFundsOutcome> record(
			WalletFundsCommand command, boolean approved, BigDecimal balance, String reason) {
		String type = "LOAD".equalsIgnoreCase(command.operation()) ? "WALLET_LOAD" : "WALLET_WITHDRAW";
		ProcessedOperation operation = new ProcessedOperation(
				command.requestId(), type, approved, balance, reason, Instant.now());
		log.info("Processed wallet funds requestId={} operation={} approved={} reason={}",
				command.requestId(), command.operation(), approved, reason);
		return processedOperationPort.save(operation)
				.map(saved -> toOutcome(saved, command));
	}

	/**
	 * Maps a stored operation into a wallet funds outcome.
	 *
	 * @param operation stored operation
	 * @param command wallet funds command
	 * @return wallet funds outcome
	 */
	private WalletFundsOutcome toOutcome(ProcessedOperation operation, WalletFundsCommand command) {
		return new WalletFundsOutcome(command.requestId(), command.walletId(), command.accountId(),
				command.operation(), operation.approved(), operation.balance(), operation.reason(),
				operation.occurredAt());
	}
}
