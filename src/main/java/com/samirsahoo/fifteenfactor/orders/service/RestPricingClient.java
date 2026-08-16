package com.samirsahoo.fifteenfactor.orders.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * Result is cached (factor 4 cache backing service, see {@link
 * com.samirsahoo.fifteenfactor.orders.config.CacheConfig}) so a burst of
 * orders for the same SKU doesn't hammer the pricing API.
 * <p>
 * The demo fallback below is a deliberate shortcut: there is no real
 * pricing service to run alongside this one, so a connection failure falls
 * back to a deterministic price instead of failing the order. In a
 * production system that fallback would be a circuit breaker with a
 * defined degraded-mode policy, not a silent catch - see the
 * fintech-modernization-demo companion repo for that pattern applied to a
 * similar external-dependency call.
 */
@Slf4j
@Component
public class RestPricingClient implements PricingClient {

    private final RestClient restClient;

    public RestPricingClient(@Value("${services.pricing.base-url}") String baseUrl) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
    }

    @Override
    @Cacheable(cacheNames = "pricing", key = "#sku + '-' + #currency")
    public long unitPriceCents(String sku, String currency) {
        try {
            PriceResponse response = restClient.get()
                    .uri("/prices/{sku}?currency={currency}", sku, currency)
                    .retrieve()
                    .body(PriceResponse.class);
            return response != null ? response.priceCents() : demoFallbackPrice(sku);
        } catch (RestClientException e) {
            log.warn("Pricing service unavailable ({}); using demo fallback price for sku={}", e.getMessage(), sku);
            return demoFallbackPrice(sku);
        }
    }

    private long demoFallbackPrice(String sku) {
        return 500 + (Math.abs(sku.hashCode()) % 20) * 100L;
    }

    private record PriceResponse(String sku, long priceCents, String currency) {
    }
}
