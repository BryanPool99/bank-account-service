package com.bank.account.application.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.bank.account.application.model.ProcessedOperation;
import com.bank.account.application.model.WalletFundsCommand;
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
 * Verifies Yanki wallet load and withdraw behaviour against the linked account.
 */
class WalletFundsServiceTest {

	private AccountPersistencePort persistencePort;

	private ProcessedOperationPort processedOperationPort;

	private AccountEventPublisherPort eventPublisherPort;

	private WalletFundsService service;

	/**
	 * Creates fresh output-port test doubles for each test.
	 */
	@BeforeEach
	void setUp() {
		persistencePort = org.mockito.Mockito.mock(AccountPersistencePort.class);
		processedOperationPort = org.mockito.Mockito.mock(ProcessedOperationPort.class);
		eventPublisherPort = org.mockito.Mockito.mock(AccountEventPublisherPort.class);
		service = new WalletFundsService(persistencePort, processedOperationPort, eventPublisherPort);
		when(processedOperationPort.save(any(ProcessedOperation.class)))
				.thenAnswer(invocation -> Single.just(invocation.getArgument(0)));
	}

	/**
	 * Debits the linked account when the wallet is loaded.
	 */
	@Test
	void processLoadDebitsAccount() {
		when(processedOperationPort.findById("request-1")).thenReturn(Maybe.empty());
		when(persistencePort.findById("account-1"))
				.thenReturn(Maybe.just(account(new BigDecimal("100.00"))));
		when(persistencePort.save(any(Account.class)))
				.thenAnswer(invocation -> Single.just(invocation.getArgument(0)));

		service.process(command("request-1", "LOAD", new BigDecimal("50.00")))
				.test()
				.assertValue(outcome -> outcome.approved()
						&& outcome.balance().equals(new BigDecimal("50.00")))
				.assertComplete()
				.assertNoErrors();

		verify(eventPublisherPort).publishBalanceUpdated(any(Account.class),
				any(BigDecimal.class), any());
	}

	/**
	 * Credits the linked account when the wallet is withdrawn.
	 */
	@Test
	void processWithdrawCreditsAccount() {
		when(processedOperationPort.findById("request-1")).thenReturn(Maybe.empty());
		when(persistencePort.findById("account-1"))
				.thenReturn(Maybe.just(account(new BigDecimal("100.00"))));
		when(persistencePort.save(any(Account.class)))
				.thenAnswer(invocation -> Single.just(invocation.getArgument(0)));

		service.process(command("request-1", "WITHDRAW", new BigDecimal("40.00")))
				.test()
				.assertValue(outcome -> outcome.approved()
						&& outcome.balance().equals(new BigDecimal("140.00")))
				.assertComplete()
				.assertNoErrors();
	}

	/**
	 * Rejects a wallet load that exceeds the linked account balance.
	 */
	@Test
	void processLoadRejectsInsufficientFunds() {
		when(processedOperationPort.findById("request-1")).thenReturn(Maybe.empty());
		when(persistencePort.findById("account-1"))
				.thenReturn(Maybe.just(account(new BigDecimal("10.00"))));

		service.process(command("request-1", "LOAD", new BigDecimal("40.00")))
				.test()
				.assertValue(outcome -> !outcome.approved()
						&& "INSUFFICIENT_FUNDS".equals(outcome.reason()))
				.assertComplete()
				.assertNoErrors();

		verify(persistencePort, never()).save(any(Account.class));
	}

	/**
	 * Returns the stored outcome for an already processed request.
	 */
	@Test
	void processReturnsStoredOutcomeIdempotently() {
		when(processedOperationPort.findById("request-1"))
				.thenReturn(Maybe.just(new ProcessedOperation("request-1", "WALLET_LOAD",
						true, new BigDecimal("150.00"), "APPROVED", java.time.Instant.now())));

		service.process(command("request-1", "LOAD", new BigDecimal("50.00")))
				.test()
				.assertValue(outcome -> outcome.approved())
				.assertComplete()
				.assertNoErrors();

		verify(persistencePort, never()).findById(any());
	}

	/**
	 * Builds a wallet funds command.
	 *
	 * @param requestId idempotency identifier
	 * @param operation LOAD or WITHDRAW
	 * @param amount amount to move
	 * @return wallet funds command
	 */
	private WalletFundsCommand command(String requestId, String operation, BigDecimal amount) {
		return new WalletFundsCommand(requestId, "wallet-1", "account-1", operation, amount,
				java.time.Instant.now());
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
