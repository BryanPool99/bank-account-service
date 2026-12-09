package com.bank.account.application.service;

import com.bank.account.application.exception.AccountNotFoundException;
import com.bank.account.application.exception.AccountRuleViolationException;
import com.bank.account.application.exception.CreditServiceUnavailableException;
import com.bank.account.application.port.in.AccountUseCase;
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
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;
import java.math.BigDecimal;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Implements account use cases through customer and account output ports.
 */
@Service
public class AccountService implements AccountUseCase {

	private static final Logger log = LoggerFactory.getLogger(AccountService.class);

	private final AccountPersistencePort persistencePort;

	private final CustomerLookupPort customerLookupPort;

	private final CreditLookupPort creditLookupPort;

	private final OverdueDebtProjectionPort overdueDebtProjectionPort;

	private final AccountEventPublisherPort eventPublisherPort;

	/**
	 * Creates the use case service with its required output ports.
	 *
	 * @param persistencePort account storage port
	 * @param customerLookupPort customer lookup port
	 * @param creditLookupPort credit card lookup port
	 * @param overdueDebtProjectionPort local overdue-debt projection port
	 * @param eventPublisherPort account event publisher port
	 */
	public AccountService(
			AccountPersistencePort persistencePort,
			CustomerLookupPort customerLookupPort,
			CreditLookupPort creditLookupPort,
			OverdueDebtProjectionPort overdueDebtProjectionPort,
			AccountEventPublisherPort eventPublisherPort) {
		this.persistencePort = persistencePort;
		this.customerLookupPort = customerLookupPort;
		this.creditLookupPort = creditLookupPort;
		this.overdueDebtProjectionPort = overdueDebtProjectionPort;
		this.eventPublisherPort = eventPublisherPort;
	}

	/**
	 * Validates customer ownership and product rules before persisting an account.
	 *
	 * @param opening account opening data
	 * @return the persisted account
	 */
	@Override
	public Single<Account> create(AccountOpening opening) {
		return customerLookupPort.findById(opening.customerId())
				.flatMap(customer -> createForCustomer(opening, customer))
				.doOnSuccess(account -> log.info("Created account id={}", account.id()));
	}

	/**
	 * Streams all accounts and records completion of the query.
	 *
	 * @return all persisted accounts
	 */
	@Override
	public Flowable<Account> findAll() {
		return persistencePort.findAll()
				.doOnComplete(() -> log.debug("Completed account listing"));
	}

	/**
	 * Retrieves an account or signals that the requested ID does not exist.
	 *
	 * @param id account identifier
	 * @return the requested account
	 */
	@Override
	public Single<Account> findById(String id) {
		return persistencePort.findById(id)
				.switchIfEmpty(Maybe.error(new AccountNotFoundException(id)))
				.toSingle()
				.doOnSuccess(account -> log.debug("Found account id={}", account.id()));
	}

	/**
	 * Streams the accounts associated with a customer.
	 *
	 * @param customerId customer identifier
	 * @return the customer's accounts
	 */
	@Override
	public Flowable<Account> findByCustomerId(String customerId) {
		return persistencePort.findByCustomerId(customerId);
	}

	/**
	 * Applies account changes while preserving its owner and product type.
	 *
	 * @param id account identifier
	 * @param update requested account changes
	 * @return the persisted updated account
	 */
	@Override
	public Single<Account> update(String id, AccountUpdate update) {
		return findById(id)
				.flatMap(account -> saveUpdatedAccount(account, update))
				.doOnSuccess(account -> log.info("Updated account id={}", account.id()));
	}

	/**
	 * Deletes an account after verifying that it exists.
	 *
	 * @param id account identifier
	 * @return completion signal for deletion
	 */
	@Override
	public Completable delete(String id) {
		return findById(id)
				.flatMapCompletable(account -> persistencePort.deleteById(account.id()))
				.doOnComplete(() -> log.info("Deleted account id={}", id));
	}

	/**
	 * Applies customer-specific constraints before checking personal account limits.
	 *
	 * @param opening account opening data
	 * @param customer validated customer profile
	 * @return persisted account or a business-rule error
	 */
	private Single<Account> createForCustomer(AccountOpening opening, CustomerProfile customer) {
		return overdueDebtProjectionPort.isOverdue(customer.id())
				.flatMap(overdue -> overdue
						? Single.error(new AccountRuleViolationException(
								"Customer has overdue debt and cannot open new accounts"))
						: validateAndOpen(opening, customer));
	}

	/**
	 * Validates product rules and persists the account when they pass.
	 *
	 * @param opening account opening data
	 * @param customer validated customer profile
	 * @return persisted account or a business-rule error
	 */
	private Single<Account> validateAndOpen(AccountOpening opening, CustomerProfile customer) {
		if (customer.customerType() == CustomerType.BUSINESS) {
			if (opening.accountType() != AccountType.CHECKING) {
				return Single.error(new AccountRuleViolationException(
						"Business customers may only open checking accounts"));
			}
			if (opening.holders().isEmpty()) {
				return Single.error(new AccountRuleViolationException(
						"Business accounts require at least one holder"));
			}
		}

		if (customer.segment() == CustomerSegment.VIP && opening.accountType() != AccountType.SAVINGS) {
			return Single.error(new AccountRuleViolationException(
					"VIP customers may only open savings accounts"));
		}
		if (customer.segment() == CustomerSegment.PYME && opening.accountType() != AccountType.CHECKING) {
			return Single.error(new AccountRuleViolationException(
					"PYME customers may only open checking accounts"));
		}

		AccountOpening effectiveOpening = customer.segment() == CustomerSegment.PYME
				? new AccountOpening(
						opening.customerId(),
						opening.accountType(),
						opening.balance(),
						BigDecimal.ZERO,
						opening.monthlyMovementLimit(),
						opening.allowedDayOfMonth(),
						opening.holders(),
						opening.authorizedSigners())
				: opening;

		Account account;
		try {
			account = Account.open(
					effectiveOpening,
					UUID.randomUUID().toString().replace("-", ""),
					customer.segment());
		} catch (IllegalArgumentException exception) {
			return Single.error(new AccountRuleViolationException(exception.getMessage()));
		}

		if (customer.segment() == CustomerSegment.VIP || customer.segment() == CustomerSegment.PYME) {
			return creditLookupPort.hasCreditCard(customer.id())
					.onErrorResumeNext(failure -> failure instanceof CreditServiceUnavailableException
							? Single.error(failure)
							: Single.error(new CreditServiceUnavailableException(failure)))
					.flatMap(hasCreditCard -> hasCreditCard
							? saveAccountForCustomer(account, customer)
							: Single.error(new AccountRuleViolationException(
									"VIP and PYME accounts require an existing credit card")));
		}

		return saveAccountForCustomer(account, customer);
	}

	/**
	 * Enforces the personal single-account rule and persists the account.
	 *
	 * @param account account to persist
	 * @param customer owning customer
	 * @return persisted account
	 */
	private Single<Account> saveAccountForCustomer(Account account, CustomerProfile customer) {
		if (customer.customerType() == CustomerType.PERSONAL && account.accountType() != AccountType.FIXED_TERM) {
			return persistencePort.existsByCustomerIdAndAccountType(customer.id(), account.accountType())
					.flatMap(exists -> exists
							? Single.error(new AccountRuleViolationException(
									"Personal customers may have only one " + account.accountType() + " account"))
							: persistNewAccount(account));
		}
		return persistNewAccount(account);
	}

	/**
	 * Persists a new account and publishes its initial balance.
	 *
	 * @param account account to persist
	 * @return persisted account
	 */
	private Single<Account> persistNewAccount(Account account) {
		return persistencePort.save(account)
				.doOnSuccess(saved -> eventPublisherPort.publishBalanceUpdated(
						saved, saved.openingBalance(), "ACCOUNT_OPENED"));
	}

	/**
	 * Preserves the required holder for business accounts when holder data changes.
	 *
	 * @param account current account
	 * @param update requested account changes
	 * @return persisted account or a business-rule error
	 */
	private Single<Account> saveUpdatedAccount(Account account, AccountUpdate update) {
		Account updated = account.apply(update);
		if (update.holders() == null || !update.holders().isEmpty()) {
			return saveAndPublish(updated, account.balance());
		}
		return customerLookupPort.findById(account.customerId())
				.flatMap(customer -> customer.customerType() == CustomerType.BUSINESS
						? Single.error(new AccountRuleViolationException(
								"Business accounts require at least one holder"))
						: saveAndPublish(updated, account.balance()));
	}

	/**
	 * Persists an account and publishes its balance when it changed.
	 *
	 * @param updated account to persist
	 * @param previousBalance balance before the update
	 * @return persisted account
	 */
	private Single<Account> saveAndPublish(Account updated, BigDecimal previousBalance) {
		return persistencePort.save(updated)
				.doOnSuccess(saved -> {
					if (saved.balance().compareTo(previousBalance) != 0) {
						eventPublisherPort.publishBalanceUpdated(saved, previousBalance, "ACCOUNT_UPDATE");
					}
				});
	}
}
