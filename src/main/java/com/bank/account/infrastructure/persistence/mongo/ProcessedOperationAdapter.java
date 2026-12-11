package com.bank.account.infrastructure.persistence.mongo;

import com.bank.account.application.model.ProcessedOperation;
import com.bank.account.application.port.out.ProcessedOperationPort;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * Implements processed-operation storage with reactive MongoDB.
 */
@Repository
@RequiredArgsConstructor
public class ProcessedOperationAdapter implements ProcessedOperationPort {

	private final ProcessedOperationMongoRepository repository;

	/**
	 * Finds a previously processed operation.
	 *
	 * @param operationId idempotency identifier
	 * @return stored operation, when present
	 */
	@Override
	public Maybe<ProcessedOperation> findById(String operationId) {
		return Maybe.fromPublisher(repository.findById(operationId).map(this::toModel));
	}

	/**
	 * Stores the outcome of an operation.
	 *
	 * @param operation processed operation
	 * @return stored operation
	 */
	@Override
	public Single<ProcessedOperation> save(ProcessedOperation operation) {
		return Single.fromPublisher(repository.save(toDocument(operation)).map(this::toModel));
	}

	/**
	 * Maps a persistence document into the application model.
	 *
	 * @param document stored document
	 * @return application model
	 */
	private ProcessedOperation toModel(ProcessedOperationDocument document) {
		return new ProcessedOperation(document.getOperationId(), document.getType(), document.isApproved(),
				document.getBalance(), document.getReason(), document.getOccurredAt());
	}

	/**
	 * Maps the application model into a persistence document.
	 *
	 * @param operation application model
	 * @return persistence document
	 */
	private ProcessedOperationDocument toDocument(ProcessedOperation operation) {
		return new ProcessedOperationDocument(operation.operationId(), operation.type(), operation.approved(),
				operation.balance(), operation.reason(), operation.occurredAt());
	}
}
