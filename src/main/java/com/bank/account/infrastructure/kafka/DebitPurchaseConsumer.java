package com.bank.account.infrastructure.kafka;

import com.bank.account.application.model.DebitCardPurchaseCommand;
import com.bank.account.application.port.in.DebitPurchaseUseCase;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Consumes debit card purchases and charges the linked account.
 */
@Component
public class DebitPurchaseConsumer {

	private static final Logger log = LoggerFactory.getLogger(DebitPurchaseConsumer.class);

	private final DebitPurchaseUseCase debitPurchaseUseCase;

	private final ObjectMapper objectMapper;

	/**
	 * Creates the consumer.
	 *
	 * @param debitPurchaseUseCase purchase use case
	 * @param objectMapper JSON mapper
	 */
	public DebitPurchaseConsumer(DebitPurchaseUseCase debitPurchaseUseCase, ObjectMapper objectMapper) {
		this.debitPurchaseUseCase = debitPurchaseUseCase;
		this.objectMapper = objectMapper;
	}

	/**
	 * Consumes one purchase event.
	 *
	 * @param payload JSON event
	 */
	@KafkaListener(topics = "${bank.kafka.topics.card-purchase}")
	public void consume(String payload) {
		try {
			CardPurchaseEvent event = objectMapper.readValue(payload, CardPurchaseEvent.class);
			debitPurchaseUseCase.process(new DebitCardPurchaseCommand(
					event.movementId(), event.cardId(), event.accountId(), event.amount(),
					event.merchant(), event.occurredAt()))
					.blockingGet();
		} catch (Exception exception) {
			log.error("Could not process card purchase event: {}", payload, exception);
			throw new IllegalStateException("Could not process card purchase event", exception);
		}
	}
}
