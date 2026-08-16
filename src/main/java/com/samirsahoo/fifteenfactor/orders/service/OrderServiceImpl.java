package com.samirsahoo.fifteenfactor.orders.service;

import com.samirsahoo.fifteenfactor.orders.common.OrderNotFoundException;
import com.samirsahoo.fifteenfactor.orders.domain.Order;
import com.samirsahoo.fifteenfactor.orders.domain.OrderRepository;
import com.samirsahoo.fifteenfactor.orders.events.OrderCreatedEvent;
import com.samirsahoo.fifteenfactor.orders.events.OrderEventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final PricingClient pricingClient;
    private final OrderEventPublisher eventPublisher;

    @Override
    @Transactional
    public Order createOrder(String sku, int quantity, String currency) {
        long unitPriceCents = pricingClient.unitPriceCents(sku, currency);
        Order order = new Order(sku, quantity, unitPriceCents, currency);
        order = orderRepository.save(order);

        eventPublisher.publish(new OrderCreatedEvent(
                order.getId(), order.getSku(), order.getQuantity(), order.totalCents(), Instant.now()));

        return order;
    }

    @Override
    @Transactional(readOnly = true)
    public Order getOrder(String orderId) {
        return orderRepository.findById(orderId).orElseThrow(() -> new OrderNotFoundException(orderId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Order> listOrders() {
        return orderRepository.findAll();
    }

    @Override
    @Transactional
    public Order cancelOrder(String orderId) {
        Order order = getOrder(orderId);
        order.cancel();
        return orderRepository.save(order);
    }
}
