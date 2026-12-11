package com.bank.account.infrastructure.kafka;

import com.bank.account.application.model.WalletFundsCommand;
import com.bank.account.application.port.in.WalletFundsUseCase;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Consumes Yanki wallet funds movements and applies them to the linked account.
 */
@Component
public class WalletFundsConsumer {

	private static final Logger log = LoggerFactory.getLogger(WalletFundsConsumer.class);

	private final WalletFundsUseCase walletFundsUseCase;

	private final ObjectMapper objectMapper;

	/**
	 * Creates the consumer.
	 *
	 * @param walletFundsUseCase wallet funds use case
	 * @param objectMapper JSON mapper
	 */
	public WalletFundsConsumer(WalletFundsUseCase walletFundsUseCase, ObjectMapper objectMapper) {
		this.walletFundsUseCase = walletFundsUseCase;
		this.objectMapper = objectMapper;
	}

	/**
	 * Consumes one wallet funds event.
	 *
	 * @param payload JSON event
	 */
	@KafkaListener(topics = "${bank.kafka.topics.wallet-funds}")
	public void consume(String payload) {
		try {
			WalletFundsEvent event = objectMapper.readValue(payload, WalletFundsEvent.class);
			walletFundsUseCase.process(new WalletFundsCommand(
					event.requestId(), event.walletId(), event.accountId(), event.operation(),
					event.amount(), event.occurredAt()))
					.blockingGet();
		} catch (Exception exception) {
			log.error("Could not process wallet funds event: {}", payload, exception);
			throw new IllegalStateException("Could not process wallet funds event", exception);
		}
	}
}
