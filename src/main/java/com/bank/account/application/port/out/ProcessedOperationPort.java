package com.bank.account.application.port.out;

import com.bank.account.application.model.ProcessedOperation;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;

/**
 * Stores idempotency records for balance-changing operations.
 */
public interface ProcessedOperationPort {

	/**
	 * Finds a previously processed operation.
	 *
	 * @param operationId idempotency identifier
	 * @return the stored operation, when present
	 */
	Maybe<ProcessedOperation> findById(String operationId);

	/**
	 * Stores the outcome of an operation.
	 *
	 * @param operation processed operation
	 * @return the stored operation
	 */
	Single<ProcessedOperation> save(ProcessedOperation operation);
}
