package com.bank.account.infrastructure.kafka;

import com.bank.account.application.model.PurchaseOutcome;
import com.bank.account.application.model.WalletFundsOutcome;
import com.bank.account.application.port.out.AccountEventPublisherPort;
import com.bank.account.domain.Account;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Publishes account events to Kafka.
 */
@Component
public class KafkaAccountEventPublisher implements AccountEventPublisherPort {

	private final KafkaTemplate<String, Object> kafkaTemplate;

	private final String balanceTopic;

	private final String purchaseResultTopic;

	private final String walletResultTopic;

	/**
	 * Creates the publisher with the configured topics.
	 *
	 * @param kafkaTemplate Kafka template
	 * @param balanceTopic balance-updated topic
	 * @param purchaseResultTopic purchase-result topic
	 * @param walletResultTopic wallet-funds-result topic
	 */
	public KafkaAccountEventPublisher(
			KafkaTemplate<String, Object> kafkaTemplate,
			@Value("${bank.kafka.topics.balance-updated}") String balanceTopic,
			@Value("${bank.kafka.topics.purchase-result}") String purchaseResultTopic,
			@Value("${bank.kafka.topics.wallet-funds-result}") String walletResultTopic) {
		this.kafkaTemplate = kafkaTemplate;
		this.balanceTopic = balanceTopic;
		this.purchaseResultTopic = purchaseResultTopic;
		this.walletResultTopic = walletResultTopic;
	}

	/**
	 * Publishes the current balance of an account.
	 *
	 * @param account updated account
	 * @param previousBalance balance before the change
	 * @param reason change reason
	 */
	@Override
	public void publishBalanceUpdated(Account account, BigDecimal previousBalance, String reason) {
		kafkaTemplate.send(balanceTopic, account.id(), new AccountBalanceUpdatedEvent(
				UUID.randomUUID().toString(), account.id(), account.customerId(), previousBalance,
				account.balance(), reason, Instant.now()));
	}

	/**
	 * Publishes the outcome of a debit card purchase.
	 *
	 * @param outcome purchase outcome
	 */
	@Override
	public void publishPurchaseResult(PurchaseOutcome outcome) {
		kafkaTemplate.send(purchaseResultTopic, outcome.movementId(), new PurchaseResultEvent(
				outcome.movementId(), outcome.cardId(), outcome.accountId(), outcome.approved(),
				outcome.balance(), outcome.reason(), outcome.occurredAt()));
	}

	/**
	 * Publishes the outcome of a wallet funds movement.
	 *
	 * @param outcome wallet funds outcome
	 */
	@Override
	public void publishWalletFundsResult(WalletFundsOutcome outcome) {
		kafkaTemplate.send(walletResultTopic, outcome.requestId(), new WalletFundsResultEvent(
				outcome.requestId(), outcome.walletId(), outcome.accountId(), outcome.operation(),
				outcome.approved(), outcome.balance(), outcome.reason(), outcome.occurredAt()));
	}
}
