package com.bank.account.application.port.out;

import com.bank.account.domain.CustomerProfile;
import io.reactivex.rxjava3.core.Single;

/**
 * Defines the external customer lookup required before opening an account.
 */
public interface CustomerLookupPort {

	/**
	 * Retrieves the minimum customer information required for account rules.
	 *
	 * @param customerId customer identifier
	 * @return customer profile
	 */
	Single<CustomerProfile> findById(String customerId);
}
