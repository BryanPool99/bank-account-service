package com.bank.account.application.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.bank.account.application.model.DebitCardPurchaseCommand;
import com.bank.account.application.model.ProcessedOperation;
import com.bank.account.application.port.out.AccountEventPublisherPort;
import com.bank.account.application.port.out.AccountPersistencePort;
import com.bank.account.application.port.out.ProcessedOperationPort;
import com.bank.account.domain.Account;
import com.bank.account.domain.AccountType;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Verifies idempotent debit-card purchase charging.
 */
class DebitPurchaseServiceTest {

	private AccountPersistencePort persistencePort;

	private ProcessedOperationPort processedOperationPort;

	private AccountEventPublisherPort eventPublisherPort;

	private DebitPurchaseService service;

	/**
	 * Creates fresh output-port test doubles for each test.
	 */
	@BeforeEach
	void setUp() {
		persistencePort = org.mockito.Mockito.mock(AccountPersistencePort.class);
		processedOperationPort = org.mockito.Mockito.mock(ProcessedOperationPort.class);
		eventPublisherPort = org.mockito.Mockito.mock(AccountEventPublisherPort.class);
		service = new DebitPurchaseService(persistencePort, processedOperationPort, eventPublisherPort);
		when(processedOperationPort.save(any(ProcessedOperation.class)))
				.thenAnswer(invocation -> Single.just(invocation.getArgument(0)));
	}

	/**
	 * Debits the linked account when it has sufficient funds.
	 */
	@Test
	void processDebitsLinkedAccount() {
		Account account = account(new BigDecimal("100.00"));
		when(processedOperationPort.findById("movement-1")).thenReturn(Maybe.empty());
		when(persistencePort.findById("account-1")).thenReturn(Maybe.just(account));
		when(persistencePort.save(any(Account.class)))
				.thenAnswer(invocation -> Single.just(invocation.getArgument(0)));

		service.process(command("movement-1", new BigDecimal("30.00")))
				.test()
				.assertValue(outcome -> outcome.approved()
						&& outcome.balance().equals(new BigDecimal("70.00")))
				.assertComplete()
				.assertNoErrors();

		verify(eventPublisherPort).publishBalanceUpdated(any(Account.class),
				any(BigDecimal.class), any());
	}

	/**
	 * Rejects the purchase when the account has insufficient funds.
	 */
	@Test
	void processRejectsInsufficientFunds() {
		when(processedOperationPort.findById("movement-1")).thenReturn(Maybe.empty());
		when(persistencePort.findById("account-1"))
				.thenReturn(Maybe.just(account(new BigDecimal("10.00"))));

		service.process(command("movement-1", new BigDecimal("30.00")))
				.test()
				.assertValue(outcome -> !outcome.approved()
						&& "INSUFFICIENT_FUNDS".equals(outcome.reason()))
				.assertComplete()
				.assertNoErrors();

		verify(persistencePort, org.mockito.Mockito.never()).save(any(Account.class));
	}

	/**
	 * Returns the stored outcome for an already processed movement.
	 */
	@Test
	void processReturnsStoredOutcomeIdempotently() {
		when(processedOperationPort.findById("movement-1"))
				.thenReturn(Maybe.just(new ProcessedOperation("movement-1", "PURCHASE",
						true, new BigDecimal("70.00"), "APPROVED",
						java.time.Instant.now())));

		service.process(command("movement-1", new BigDecimal("30.00")))
				.test()
				.assertValue(outcome -> outcome.approved()
						&& outcome.balance().equals(new BigDecimal("70.00")))
				.assertComplete()
				.assertNoErrors();

		verify(persistencePort, org.mockito.Mockito.never()).findById(any());
	}

	/**
	 * Rejects the purchase when the card is not linked to an account.
	 */
	@Test
	void processRejectsUnlinkedAccount() {
		when(processedOperationPort.findById("movement-1")).thenReturn(Maybe.empty());

		service.process(new DebitCardPurchaseCommand("movement-1", "card-1", null,
				new BigDecimal("30.00"), "Store", java.time.Instant.now()))
				.test()
				.assertValue(outcome -> !outcome.approved()
						&& "ACCOUNT_NOT_LINKED".equals(outcome.reason()))
				.assertComplete()
				.assertNoErrors();
	}

	/**
	 * Builds a debit-card purchase command.
	 *
	 * @param movementId movement identifier
	 * @param amount purchase amount
	 * @return purchase command
	 */
	private DebitCardPurchaseCommand command(String movementId, BigDecimal amount) {
		return new DebitCardPurchaseCommand(movementId, "card-1", "account-1", amount,
				"Store", java.time.Instant.now());
	}

	/**
	 * Builds a savings account with the supplied balance.
	 *
	 * @param balance account balance
	 * @return account
	 */
	private Account account(BigDecimal balance) {
		return new Account("account-1", "customer-1", "ACC-1", AccountType.SAVINGS, balance,
				BigDecimal.ZERO, 5, null, List.of(), List.of());
	}
}
