package com.bank.account.infrastructure.customer;

import com.bank.account.domain.CustomerType;

/**
 * Minimal JSON response returned by customer-service.
 *
 * @param id customer identifier
 * @param customerType customer classification
 */
public record CustomerServiceResponse(String id, CustomerType customerType) {
}
