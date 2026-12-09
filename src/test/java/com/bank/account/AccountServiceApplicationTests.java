package com.bank.account;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Verifies that the account application context starts successfully.
 */
@SpringBootTest(properties = {
		"spring.cloud.config.enabled=false",
		"spring.data.mongodb.auto-index-creation=false",
		"spring.kafka.listener.auto-startup=false",
		"services.customer.url=http://localhost:8081/api/v1/customers",
		"services.credit.url=http://localhost:8083/api/v1/credits"
})
class AccountServiceApplicationTests {

	/**
	 * Loads the application context and fails if bean configuration is invalid.
	 */
	@Test
	void contextLoads() {
	}

}
