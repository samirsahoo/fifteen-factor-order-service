package com.samirsahoo.fifteenfactor.orders.events;

import java.time.Instant;

public record OrderCreatedEvent(String orderId, String sku, int quantity, long totalCents, Instant occurredAt) {
}
