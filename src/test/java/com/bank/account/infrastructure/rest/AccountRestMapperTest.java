package com.bank.account.infrastructure.rest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.bank.account.domain.AccountType;
import com.bank.account.domain.AccountUpdate;
import com.bank.account.domain.PersonInfo;
import com.bank.account.infrastructure.rest.generated.model.AccountUpdateRequest;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Verifies conversion between generated request models and domain values.
 */
class AccountRestMapperTest {

	private final AccountRestMapper mapper = new AccountRestMapper();

	/**
	 * Preserves omitted holder lists when mapping a partial account update.
	 */
	@Test
	void toUpdatePreservesOmittedHolderLists() {
		AccountUpdateRequest request = new AccountUpdateRequest();
		request.setBalance(new BigDecimal("200.00"));

		AccountUpdate update = mapper.toUpdate(request);

		assertEquals(new BigDecimal("200.00"), update.balance());
		assertNull(update.holders());
		assertNull(update.authorizedSigners());
	}

	/**
	 * Maps account holder identities from the generated API model.
	 */
	@Test
	void toUpdateMapsSuppliedHolders() {
		AccountUpdateRequest request = new AccountUpdateRequest();
		request.setHolders(List.of(
				new com.bank.account.infrastructure.rest.generated.model.PersonInfo()
						.fullName("Jane Doe")
						.documentNumber("12345678")));

		AccountUpdate update = mapper.toUpdate(request);

		assertEquals(List.of(new PersonInfo("Jane Doe", "12345678")), update.holders());
	}
}
