package com.samirsahoo.fifteenfactor.orders.domain;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, String> {

    List<Order> findByStatusAndCancelledAtBefore(OrderStatus status, Instant cutoff);
}
