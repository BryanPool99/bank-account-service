package com.bank.account.application.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.bank.account.application.exception.AccountRuleViolationException;
import com.bank.account.application.port.out.AccountEventPublisherPort;
import com.bank.account.application.port.out.AccountPersistencePort;
import com.bank.account.application.port.out.CreditLookupPort;
import com.bank.account.application.port.out.CustomerLookupPort;
import com.bank.account.application.port.out.OverdueDebtProjectionPort;
import com.bank.account.domain.Account;
import com.bank.account.domain.AccountOpening;
import com.bank.account.domain.AccountType;
import com.bank.account.domain.AccountUpdate;
import com.bank.account.domain.CustomerProfile;
import com.bank.account.domain.CustomerSegment;
import com.bank.account.domain.CustomerType;
import com.bank.account.domain.PersonInfo;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Verifies account opening rules and persistence orchestration.
 */
class AccountServiceTest {

	private AccountPersistencePort persistencePort;

	private CustomerLookupPort customerLookupPort;

	private CreditLookupPort creditLookupPort;

	private OverdueDebtProjectionPort overdueDebtProjectionPort;

	private AccountEventPublisherPort eventPublisherPort;

	private AccountService service;

	/**
	 * Creates fresh output-port test doubles for each test.
	 */
	@BeforeEach
	void setUp() {
		persistencePort = org.mockito.Mockito.mock(AccountPersistencePort.class);
		customerLookupPort = org.mockito.Mockito.mock(CustomerLookupPort.class);
		creditLookupPort = org.mockito.Mockito.mock(CreditLookupPort.class);
		overdueDebtProjectionPort = org.mockito.Mockito.mock(OverdueDebtProjectionPort.class);
		eventPublisherPort = org.mockito.Mockito.mock(AccountEventPublisherPort.class);
		when(overdueDebtProjectionPort.isOverdue(any())).thenReturn(Single.just(false));
		service = new AccountService(persistencePort, customerLookupPort, creditLookupPort,
				overdueDebtProjectionPort, eventPublisherPort);
	}

	/**
	 * Opens a personal savings account when no account of that type exists.
	 */
	@Test
	void createAllowsFirstPersonalSavingsAccount() {
		when(customerLookupPort.findById("customer-1"))
				.thenReturn(Single.just(new CustomerProfile("customer-1", CustomerType.PERSONAL)));
		when(persistencePort.existsByCustomerIdAndAccountType("customer-1", AccountType.SAVINGS))
				.thenReturn(Single.just(false));
		when(persistencePort.save(any(Account.class)))
				.thenAnswer(invocation -> Single.just(invocation.getArgument(0)));

		service.create(opening(AccountType.SAVINGS, List.of()))
				.test()
				.assertValue(account -> account.accountType() == AccountType.SAVINGS
						&& account.maintenanceFee().signum() == 0
						&& account.monthlyMovementLimit() == 5)
				.assertComplete()
				.assertNoErrors();
	}

	/**
	 * Rejects a second savings account for a personal customer.
	 */
	@Test
	void createRejectsDuplicatePersonalSavingsAccount() {
		when(customerLookupPort.findById("customer-1"))
				.thenReturn(Single.just(new CustomerProfile("customer-1", CustomerType.PERSONAL)));
		when(persistencePort.existsByCustomerIdAndAccountType("customer-1", AccountType.SAVINGS))
				.thenReturn(Single.just(true));

		service.create(opening(AccountType.SAVINGS, List.of()))
				.test()
				.assertError(AccountRuleViolationException.class);

		verify(persistencePort, never()).save(any(Account.class));
	}

	/**
	 * Blocks account creation when the customer has overdue credit debt.
	 */
	@Test
	void createRejectsCustomerWithOverdueDebt() {
		when(customerLookupPort.findById("customer-1"))
				.thenReturn(Single.just(new CustomerProfile("customer-1", CustomerType.PERSONAL)));
		when(overdueDebtProjectionPort.isOverdue("customer-1")).thenReturn(Single.just(true));

		service.create(opening(AccountType.SAVINGS, List.of()))
				.test()
				.assertError(AccountRuleViolationException.class);

		verify(persistencePort, never()).save(any(Account.class));
	}

	/**
	 * Allows business checking accounts when at least one holder is supplied.
	 */
	@Test
	void createAllowsBusinessCheckingWithHolder() {		when(customerLookupPort.findById("customer-1"))
				.thenReturn(Single.just(new CustomerProfile("customer-1", CustomerType.BUSINESS)));
		when(persistencePort.save(any(Account.class)))
				.thenAnswer(invocation -> Single.just(invocation.getArgument(0)));

		service.create(opening(AccountType.CHECKING,
						List.of(new PersonInfo("Jane Doe", "12345678"))))
				.test()
				.assertValue(account -> account.accountType() == AccountType.CHECKING
						&& account.holders().size() == 1)
				.assertComplete()
				.assertNoErrors();

		verify(persistencePort, never())
				.existsByCustomerIdAndAccountType(any(), any());
	}

	@Test
	void createAllowsVipSavingsWithExistingCreditCard() {
		when(customerLookupPort.findById("customer-1"))
				.thenReturn(Single.just(new CustomerProfile(
						"customer-1", CustomerType.PERSONAL, CustomerSegment.VIP)));
		when(creditLookupPort.hasCreditCard("customer-1")).thenReturn(Single.just(true));
		when(persistencePort.existsByCustomerIdAndAccountType("customer-1", AccountType.SAVINGS))
				.thenReturn(Single.just(false));
		when(persistencePort.save(any(Account.class)))
				.thenAnswer(invocation -> Single.just(invocation.getArgument(0)));

		service.create(opening(AccountType.SAVINGS, List.of()))
				.test()
				.assertValue(account -> account.accountType() == AccountType.SAVINGS)
				.assertComplete()
				.assertNoErrors();
	}

	@Test
	void createRejectsVipSavingsWithoutExistingCreditCard() {
		when(customerLookupPort.findById("customer-1"))
				.thenReturn(Single.just(new CustomerProfile(
						"customer-1", CustomerType.PERSONAL, CustomerSegment.VIP)));
		when(creditLookupPort.hasCreditCard("customer-1")).thenReturn(Single.just(false));

		service.create(opening(AccountType.SAVINGS, List.of()))
				.test()
				.assertError(AccountRuleViolationException.class);

		verify(persistencePort, never()).save(any(Account.class));
	}

	@Test
	void createOpensPymeCheckingWithoutMaintenanceFee() {
		when(customerLookupPort.findById("customer-1"))
				.thenReturn(Single.just(new CustomerProfile(
						"customer-1", CustomerType.BUSINESS, CustomerSegment.PYME)));
		when(creditLookupPort.hasCreditCard("customer-1")).thenReturn(Single.just(true));
		when(persistencePort.save(any(Account.class)))
				.thenAnswer(invocation -> Single.just(invocation.getArgument(0)));

		service.create(opening(AccountType.CHECKING,
						List.of(new PersonInfo("Jane Doe", "12345678"))))
				.test()
				.assertValue(account -> account.accountType() == AccountType.CHECKING
						&& account.maintenanceFee().signum() == 0)
				.assertComplete()
				.assertNoErrors();
	}

	/**
	 * Rejects business accounts that are not checking accounts.
	 */
	@Test
	void createRejectsBusinessSavingsAccount() {
		when(customerLookupPort.findById("customer-1"))
				.thenReturn(Single.just(new CustomerProfile("customer-1", CustomerType.BUSINESS)));

		service.create(opening(AccountType.SAVINGS,
						List.of(new PersonInfo("Jane Doe", "12345678"))))
				.test()
				.assertError(AccountRuleViolationException.class);

		verify(persistencePort, never()).save(any(Account.class));
	}

	/**
	 * Rejects business checking accounts that do not identify a holder.
	 */
	@Test
	void createRejectsBusinessCheckingWithoutHolder() {
		when(customerLookupPort.findById("customer-1"))
				.thenReturn(Single.just(new CustomerProfile("customer-1", CustomerType.BUSINESS)));

		service.create(opening(AccountType.CHECKING, List.of()))
				.test()
				.assertError(AccountRuleViolationException.class);

		verify(persistencePort, never()).save(any(Account.class));
	}

	/**
	 * Allows multiple fixed-term accounts for a personal customer.
	 */
	@Test
	void createDoesNotApplySingleAccountLimitToPersonalFixedTerm() {
		when(customerLookupPort.findById("customer-1"))
				.thenReturn(Single.just(new CustomerProfile("customer-1", CustomerType.PERSONAL)));
		when(persistencePort.save(any(Account.class)))
				.thenAnswer(invocation -> Single.just(invocation.getArgument(0)));

		service.create(opening(AccountType.FIXED_TERM, List.of()))
				.test()
				.assertValue(account -> account.accountType() == AccountType.FIXED_TERM)
				.assertComplete()
				.assertNoErrors();

		verify(persistencePort, never())
				.existsByCustomerIdAndAccountType(any(), any());
	}

	/**
	 * Prevents removing every holder from an existing business account.
	 */
	@Test
	void updateRejectsRemovingEveryBusinessAccountHolder() {
		Account account = new Account(
				"account-1",
				"customer-1",
				"12345678901234567890123456789012",
				AccountType.CHECKING,
				new BigDecimal("100.00"),
				new BigDecimal("5.00"),
				null,
				null,
				List.of(new PersonInfo("Jane Doe", "12345678")),
				List.of());
		when(persistencePort.findById("account-1")).thenReturn(Maybe.just(account));
		when(customerLookupPort.findById("customer-1"))
				.thenReturn(Single.just(new CustomerProfile("customer-1", CustomerType.BUSINESS)));

		service.update("account-1", new AccountUpdate(null, null, null, null, List.of(), null))
				.test()
				.assertError(AccountRuleViolationException.class);

		verify(persistencePort, never()).save(any(Account.class));
	}

	/**
	 * Builds valid opening data for the requested account type.
	 *
	 * @param accountType product type
	 * @param holders account holders
	 * @return account opening command
	 */
	private AccountOpening opening(AccountType accountType, List<PersonInfo> holders) {
		BigDecimal fee = accountType == AccountType.CHECKING ? new BigDecimal("5.00") : null;
		Integer movementLimit = accountType == AccountType.SAVINGS ? 5 : null;
		Integer allowedDay = accountType == AccountType.FIXED_TERM ? 15 : null;
		return new AccountOpening(
				"customer-1",
				accountType,
				new BigDecimal("100.00"),
				fee,
				movementLimit,
				allowedDay,
				holders,
				List.of());
	}
}
