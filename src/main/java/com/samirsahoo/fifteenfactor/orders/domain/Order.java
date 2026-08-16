package com.samirsahoo.fifteenfactor.orders.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

/**
 * Factor 6 (Processes): this is the only place order state lives. The
 * process itself is stateless and disposable - kill any instance and no
 * order data is lost, because none of it was ever held in memory.
 */
@Entity
@Table(name = "orders") // "order" is a reserved SQL keyword
@Getter
@Setter
@NoArgsConstructor
public class Order {

    @Id
    private String id = UUID.randomUUID().toString();

    @Column(nullable = false)
    private String sku;

    @Column(nullable = false)
    private int quantity;

    @Column(nullable = false)
    private long unitPriceCents;

    @Column(nullable = false)
    private String currency;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status;

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    private Instant cancelledAt;

    public Order(String sku, int quantity, long unitPriceCents, String currency) {
        this.sku = sku;
        this.quantity = quantity;
        this.unitPriceCents = unitPriceCents;
        this.currency = currency;
        this.status = OrderStatus.CREATED;
    }

    public long totalCents() {
        return unitPriceCents * quantity;
    }

    public void cancel() {
        this.status = OrderStatus.CANCELLED;
        this.cancelledAt = Instant.now();
    }
}
