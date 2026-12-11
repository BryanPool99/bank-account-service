package com.bank.account.application.service;

import com.bank.account.application.port.in.OverdueDebtUseCase;
import com.bank.account.application.port.out.OverdueDebtProjectionPort;
import io.reactivex.rxjava3.core.Completable;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Applies overdue-debt transitions to the local customer projection.
 */
@Service
@RequiredArgsConstructor
public class OverdueDebtProjectionService implements OverdueDebtUseCase {

	private static final Logger log = LoggerFactory.getLogger(OverdueDebtProjectionService.class);

	private final OverdueDebtProjectionPort projectionPort;

	/**
	 * Applies a {@code DETECTED} or {@code CLEARED} transition.
	 *
	 * @param customerId customer identifier
	 * @param creditId affected credit identifier
	 * @param status transition status
	 * @param reason human-readable justification
	 * @return completion signal
	 */
	@Override
	public Completable applyStatus(String customerId, String creditId, String status, String reason) {
		if (customerId == null || customerId.isBlank() || creditId == null || creditId.isBlank()) {
			return Completable.error(new IllegalArgumentException("Customer and credit identifiers are required"));
		}
		if ("DETECTED".equalsIgnoreCase(status)) {
			return projectionPort.markOverdue(customerId, creditId, reason)
					.doOnComplete(() -> log.info("Marked customer {} overdue for credit {}", customerId, creditId));
		}
		if ("CLEARED".equalsIgnoreCase(status)) {
			return projectionPort.clearOverdue(customerId, creditId)
					.doOnComplete(() -> log.info("Cleared overdue credit {} for customer {}", creditId, customerId));
		}
		return Completable.error(new IllegalArgumentException("Unsupported overdue debt status: " + status));
	}
}
