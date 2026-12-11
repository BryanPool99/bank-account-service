package com.bank.account.application.port.in;

import io.reactivex.rxjava3.core.Completable;

/**
 * Applies overdue-debt transitions to the local customer projection.
 */
public interface OverdueDebtUseCase {

	/**
	 * Applies a {@code DETECTED} or {@code CLEARED} transition.
	 *
	 * @param customerId customer identifier
	 * @param creditId affected credit identifier
	 * @param status transition status
	 * @param reason human-readable justification
	 * @return completion signal
	 */
	Completable applyStatus(String customerId, String creditId, String status, String reason);
}
