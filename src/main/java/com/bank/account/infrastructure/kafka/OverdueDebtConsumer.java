package com.bank.account.infrastructure.kafka;

import com.bank.account.application.port.in.OverdueDebtUseCase;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Applies overdue-debt events to the local projection.
 */
@Component
public class OverdueDebtConsumer {

	private static final Logger log = LoggerFactory.getLogger(OverdueDebtConsumer.class);

	private final OverdueDebtUseCase overdueDebtUseCase;

	private final ObjectMapper objectMapper;

	/**
	 * Creates the consumer.
	 *
	 * @param overdueDebtUseCase overdue projection use case
	 * @param objectMapper JSON mapper
	 */
	public OverdueDebtConsumer(OverdueDebtUseCase overdueDebtUseCase, ObjectMapper objectMapper) {
		this.overdueDebtUseCase = overdueDebtUseCase;
		this.objectMapper = objectMapper;
	}

	/**
	 * Consumes one overdue-debt event.
	 *
	 * @param payload JSON event
	 */
	@KafkaListener(topics = "${bank.kafka.topics.overdue-debt}")
	public void consume(String payload) {
		try {
			OverdueDebtEvent event = objectMapper.readValue(payload, OverdueDebtEvent.class);
			overdueDebtUseCase.applyStatus(event.customerId(), event.creditId(), event.status(), event.reason())
					.blockingAwait();
		} catch (Exception exception) {
			log.error("Could not process overdue-debt event: {}", payload, exception);
		}
	}
}
