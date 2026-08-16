package com.samirsahoo.fifteenfactor.orders.service;

/**
 * Factor 4 (Backing Services): a third attached resource alongside the
 * database and the message queue - an external pricing API, addressed only
 * through {@code services.pricing.base-url}. Swapping the sandbox pricing
 * API for the production one is a config change, never a code change.
 */
public interface PricingClient {

    long unitPriceCents(String sku, String currency);
}
