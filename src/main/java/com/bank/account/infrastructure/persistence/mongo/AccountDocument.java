package com.bank.account.infrastructure.persistence.mongo;

import com.bank.account.domain.AccountType;
import com.bank.account.domain.CustomerSegment;
import com.bank.account.domain.PersonInfo;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * MongoDB representation of a bank account.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "accounts")
public class AccountDocument {

	@Id
	private String id;

	@Indexed
	private String customerId;

	@Indexed(unique = true)
	private String accountNumber;

	private AccountType accountType;

	private BigDecimal balance;

	private BigDecimal maintenanceFee;

	private Integer monthlyMovementLimit;

	private Integer allowedDayOfMonth;

	private List<PersonInfo> holders;

	private List<PersonInfo> authorizedSigners;

	private CustomerSegment customerSegment;

	private BigDecimal openingBalance;

	private Instant openedAt;

	public AccountDocument(
			String id,
			String customerId,
			String accountNumber,
			AccountType accountType,
			BigDecimal balance,
			BigDecimal maintenanceFee,
			Integer monthlyMovementLimit,
			Integer allowedDayOfMonth,
			List<PersonInfo> holders,
			List<PersonInfo> authorizedSigners) {
		this(id, customerId, accountNumber, accountType, balance, maintenanceFee,
				monthlyMovementLimit, allowedDayOfMonth, holders, authorizedSigners,
				CustomerSegment.STANDARD, balance, Instant.EPOCH);
	}
}
