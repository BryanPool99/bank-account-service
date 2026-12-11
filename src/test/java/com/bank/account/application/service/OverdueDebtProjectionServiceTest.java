package com.bank.account.application.service;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.never;

import com.bank.account.application.port.out.OverdueDebtProjectionPort;
import io.reactivex.rxjava3.core.Completable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Verifies overdue-debt projection transitions.
 */
class OverdueDebtProjectionServiceTest {

	private OverdueDebtProjectionPort projectionPort;

	private OverdueDebtProjectionService service;

	/**
	 * Creates a fresh projection test double for each test.
	 */
	@BeforeEach
	void setUp() {
		projectionPort = org.mockito.Mockito.mock(OverdueDebtProjectionPort.class);
		service = new OverdueDebtProjectionService(projectionPort);
	}

	/**
	 * Marks the customer overdue when a {@code DETECTED} transition arrives.
	 */
	@Test
	void applyStatusMarksOverdue() {
		when(projectionPort.markOverdue("customer-1", "credit-1", "past due"))
				.thenReturn(Completable.complete());

		service.applyStatus("customer-1", "credit-1", "DETECTED", "past due")
				.test()
				.assertComplete()
				.assertNoErrors();

		verify(projectionPort).markOverdue("customer-1", "credit-1", "past due");
	}

	/**
	 * Clears the customer overdue flag when a {@code CLEARED} transition arrives.
	 */
	@Test
	void applyStatusClearsOverdue() {
		when(projectionPort.clearOverdue("customer-1", "credit-1"))
				.thenReturn(Completable.complete());

		service.applyStatus("customer-1", "credit-1", "CLEARED", null)
				.test()
				.assertComplete()
				.assertNoErrors();

		verify(projectionPort).clearOverdue("customer-1", "credit-1");
	}

	/**
	 * Rejects unsupported transition statuses.
	 */
	@Test
	void applyStatusRejectsUnknownStatus() {
		service.applyStatus("customer-1", "credit-1", "UNKNOWN", "reason")
				.test()
				.assertError(IllegalArgumentException.class);

		verify(projectionPort, never()).markOverdue(org.mockito.ArgumentMatchers.any(),
				org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
	}
}
