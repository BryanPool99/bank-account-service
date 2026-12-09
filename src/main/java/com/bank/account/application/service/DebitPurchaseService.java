package com.bank.account.application.service;

import com.bank.account.application.model.DebitCardPurchaseCommand;
import com.bank.account.application.model.ProcessedOperation;
import com.bank.account.application.model.PurchaseOutcome;
import com.bank.account.application.port.in.DebitPurchaseUseCase;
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
 * Debits card purchases from the linked account, idempotently.
 */
@Service
@RequiredArgsConstructor
public class DebitPurchaseService implements DebitPurchaseUseCase {

	private static final Logger log = LoggerFactory.getLogger(DebitPurchaseService.class);

	private static final String TYPE = "PURCHASE";

	private final AccountPersistencePort persistencePort;

	private final ProcessedOperationPort processedOperationPort;

	private final AccountEventPublisherPort eventPublisherPort;

	/**
	 * Debits the purchase amount from the linked account.
	 *
	 * @param command purchase command
	 * @return purchase outcome
	 */
	@Override
	public Single<PurchaseOutcome> process(DebitCardPurchaseCommand command) {
		if (command == null || command.movementId() == null || command.movementId().isBlank()
				|| command.amount() == null || command.amount().signum() <= 0) {
			return Single.error(new IllegalArgumentException("Movement identifier and a positive amount are required"));
		}
		return processedOperationPort.findById(command.movementId())
				.map(existing -> toOutcome(existing, command))
				.switchIfEmpty(Single.defer(() -> processNew(command)))
				.doOnSuccess(eventPublisherPort::publishPurchaseResult);
	}

	/**
	 * Processes a purchase that has not been seen before.
	 *
	 * @param command purchase command
	 * @return purchase outcome
	 */
	private Single<PurchaseOutcome> processNew(DebitCardPurchaseCommand command) {
		if (command.accountId() == null || command.accountId().isBlank()) {
			return record(command, false, null, "ACCOUNT_NOT_LINKED");
		}
		return persistencePort.findById(command.accountId())
				.flatMapSingle(account -> charge(command, account))
				.switchIfEmpty(Single.defer(() -> record(command, false, null, "ACCOUNT_NOT_FOUND")));
	}

	/**
	 * Charges the purchase against a located account.
	 *
	 * @param command purchase command
	 * @param account current account
	 * @return purchase outcome
	 */
	private Single<PurchaseOutcome> charge(DebitCardPurchaseCommand command, Account account) {
		if (account.balance().compareTo(command.amount()) < 0) {
			return record(command, false, account.balance(), "INSUFFICIENT_FUNDS");
		}
		Account debited = account.debit(command.amount());
		return persistencePort.save(debited)
				.flatMap(saved -> {
					eventPublisherPort.publishBalanceUpdated(saved, account.balance(), "DEBIT_CARD_PURCHASE");
					return record(command, true, saved.balance(), "APPROVED");
				});
	}

	/**
	 * Stores and maps the outcome of a purchase.
	 *
	 * @param command purchase command
	 * @param approved whether it was applied
	 * @param balance resulting balance
	 * @param reason outcome reason
	 * @return stored outcome
	 */
	private Single<PurchaseOutcome> record(
			DebitCardPurchaseCommand command, boolean approved, BigDecimal balance, String reason) {
		ProcessedOperation operation = new ProcessedOperation(
				command.movementId(), TYPE, approved, balance, reason, Instant.now());
		log.info("Processed card purchase movementId={} approved={} reason={}",
				command.movementId(), approved, reason);
		return processedOperationPort.save(operation)
				.map(saved -> toOutcome(saved, command));
	}

	/**
	 * Maps a stored operation into a purchase outcome.
	 *
	 * @param operation stored operation
	 * @param command purchase command
	 * @return purchase outcome
	 */
	private PurchaseOutcome toOutcome(ProcessedOperation operation, DebitCardPurchaseCommand command) {
		return new PurchaseOutcome(command.movementId(), command.cardId(), command.accountId(),
				operation.approved(), operation.balance(), operation.reason(), operation.occurredAt());
	}
}
