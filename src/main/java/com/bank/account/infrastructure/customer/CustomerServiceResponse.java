package com.bank.account.infrastructure.customer;

import com.bank.account.domain.CustomerType;
import com.bank.account.domain.CustomerSegment;

/**
 * Minimal JSON response returned by customer-service.
 *
 * @param id customer identifier
 * @param customerType customer classification
 */
public record CustomerServiceResponse(String id, CustomerType customerType, CustomerSegment profile) {
}
