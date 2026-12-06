package com.bank.account.infrastructure.persistence.mongo;

import com.bank.account.domain.AccountType;
import com.bank.account.domain.PersonInfo;
import java.math.BigDecimal;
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
}
