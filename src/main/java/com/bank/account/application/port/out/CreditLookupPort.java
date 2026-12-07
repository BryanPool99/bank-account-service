package com.bank.account.application.port.out;

import io.reactivex.rxjava3.core.Single;

/**
 * Looks up whether a customer has a credit card product.
 */
public interface CreditLookupPort {

	Single<Boolean> hasCreditCard(String customerId);
}
