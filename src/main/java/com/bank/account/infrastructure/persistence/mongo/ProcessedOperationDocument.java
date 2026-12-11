package com.bank.account.infrastructure.persistence.mongo;

import java.math.BigDecimal;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * MongoDB record used to make balance-changing operations idempotent.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "processed_operations")
public class ProcessedOperationDocument {

	@Id
	private String operationId;

	private String type;

	private boolean approved;

	private BigDecimal balance;

	private String reason;

	private Instant occurredAt;
}
