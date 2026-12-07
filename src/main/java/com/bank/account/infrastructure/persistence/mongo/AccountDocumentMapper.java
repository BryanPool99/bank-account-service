package com.bank.account.infrastructure.persistence.mongo;

import com.bank.account.domain.Account;
import org.springframework.stereotype.Component;

/**
 * Maps between account domain objects and MongoDB documents.
 */
@Component
public class AccountDocumentMapper {

	/**
	 * Converts an account into its MongoDB representation.
	 *
	 * @param account domain account
	 * @return MongoDB account document
	 */
	public AccountDocument toDocument(Account account) {
		return new AccountDocument(
				account.id(),
				account.customerId(),
				account.accountNumber(),
				account.accountType(),
				account.balance(),
				account.maintenanceFee(),
				account.monthlyMovementLimit(),
				account.allowedDayOfMonth(),
				account.holders(),
				account.authorizedSigners(),
				account.customerSegment(),
				account.openingBalance(),
				account.openedAt());
	}

	/**
	 * Converts a MongoDB document into an account domain object.
	 *
	 * @param document persisted account document
	 * @return domain account
	 */
	public Account toDomain(AccountDocument document) {
		return new Account(
				document.getId(),
				document.getCustomerId(),
				document.getAccountNumber(),
				document.getAccountType(),
				document.getBalance(),
				document.getMaintenanceFee(),
				document.getMonthlyMovementLimit(),
				document.getAllowedDayOfMonth(),
				document.getHolders(),
				document.getAuthorizedSigners(),
				document.getCustomerSegment(),
				document.getOpeningBalance(),
				document.getOpenedAt());
	}
}
