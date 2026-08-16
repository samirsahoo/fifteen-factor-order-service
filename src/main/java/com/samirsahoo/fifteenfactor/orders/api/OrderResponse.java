package com.samirsahoo.fifteenfactor.orders.api;

import com.samirsahoo.fifteenfactor.orders.domain.Order;
import com.samirsahoo.fifteenfactor.orders.domain.OrderStatus;

import java.time.Instant;

public record OrderResponse(
        String id,
        String sku,
        int quantity,
        long unitPriceCents,
        long totalCents,
        String currency,
        OrderStatus status,
        Instant createdAt) {

    public static OrderResponse from(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getSku(),
                order.getQuantity(),
                order.getUnitPriceCents(),
                order.totalCents(),
                order.getCurrency(),
                order.getStatus(),
                order.getCreatedAt());
    }
}
