package com.bank.account.infrastructure.rest;

import com.bank.account.domain.Account;
import com.bank.account.domain.AccountOpening;
import com.bank.account.domain.AccountType;
import com.bank.account.domain.AccountUpdate;
import com.bank.account.domain.PersonInfo;
import com.bank.account.infrastructure.rest.generated.model.AccountRequest;
import com.bank.account.infrastructure.rest.generated.model.AccountResponse;
import com.bank.account.infrastructure.rest.generated.model.AccountUpdateRequest;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Maps between generated REST models and account domain objects.
 */
@Component
public class AccountRestMapper {

	/**
	 * Converts an API create request into account opening data.
	 *
	 * @param request generated account request
	 * @return account opening command
	 */
	public AccountOpening toOpening(AccountRequest request) {
		return new AccountOpening(
				request.getCustomerId(),
				AccountType.valueOf(request.getAccountType().name()),
				request.getBalance(),
				request.getMaintenanceFee(),
				request.getMonthlyMovementLimit(),
				request.getAllowedDayOfMonth(),
				toDomainPeople(request.getHolders()),
				toDomainPeople(request.getAuthorizedSigners()));
	}

	/**
	 * Converts a partial update request into domain update data.
	 *
	 * @param request generated update request
	 * @return account update
	 */
	public AccountUpdate toUpdate(AccountUpdateRequest request) {
		return new AccountUpdate(
				request.getBalance(),
				request.getMaintenanceFee(),
				request.getMonthlyMovementLimit(),
				request.getAllowedDayOfMonth(),
				toDomainPeople(request.getHolders()),
				toDomainPeople(request.getAuthorizedSigners()));
	}

	/**
	 * Converts an account domain object into its generated API response.
	 *
	 * @param account domain account
	 * @return generated API response
	 */
	public AccountResponse toResponse(Account account) {
		AccountResponse response = new AccountResponse(
				account.customerId(),
				AccountResponse.AccountTypeEnum.valueOf(account.accountType().name()),
				account.balance());
		response.setId(account.id());
		response.setAccountNumber(account.accountNumber());
		response.setMaintenanceFee(account.maintenanceFee());
		response.setCustomerSegment(AccountResponse.CustomerSegmentEnum.valueOf(account.customerSegment().name()));
		response.setOpeningBalance(account.openingBalance());
		response.setOpenedAt(account.openedAt().atOffset(java.time.ZoneOffset.UTC));
		response.setMonthlyMovementLimit(account.monthlyMovementLimit());
		response.setAllowedDayOfMonth(account.allowedDayOfMonth());
		response.setHolders(toRestPeople(account.holders()));
		response.setAuthorizedSigners(toRestPeople(account.authorizedSigners()));
		return response;
	}

	/**
	 * Converts generated API identities to domain identities.
	 *
	 * @param people generated identities, or null when omitted by a partial update
	 * @return domain identities, or null when the field was omitted
	 */
	private List<PersonInfo> toDomainPeople(
			List<com.bank.account.infrastructure.rest.generated.model.PersonInfo> people) {
		return people == null
				? null
				: people.stream().map(person -> new PersonInfo(person.getFullName(), person.getDocumentNumber())).toList();
	}

	/**
	 * Converts domain people to generated API response models.
	 *
	 * @param people domain identities
	 * @return generated API identities
	 */
	private List<com.bank.account.infrastructure.rest.generated.model.PersonInfo> toRestPeople(List<PersonInfo> people) {
		return people.stream()
				.map(person -> new com.bank.account.infrastructure.rest.generated.model.PersonInfo()
						.fullName(person.fullName())
						.documentNumber(person.documentNumber()))
				.toList();
	}
}
