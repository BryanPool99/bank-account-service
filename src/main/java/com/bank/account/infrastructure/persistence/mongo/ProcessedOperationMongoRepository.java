package com.bank.account.infrastructure.persistence.mongo;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

/**
 * Reactive repository for processed balance operations.
 */
public interface ProcessedOperationMongoRepository
		extends ReactiveMongoRepository<ProcessedOperationDocument, String> {
}
