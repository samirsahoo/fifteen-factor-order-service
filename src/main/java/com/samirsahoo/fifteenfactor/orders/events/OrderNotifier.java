package com.samirsahoo.fifteenfactor.orders.events;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Stands in for a downstream consumer (e.g. a notification or analytics
 * service) reacting to order events off the queue. In the local profile it
 * receives events straight off the in-memory bus; in docker/prod the
 * equivalent reaction happens in {@code RedisOrderEventSubscriber}, having
 * actually crossed a network boundary via the attached Redis broker.
 */
@Slf4j
@Component
public class OrderNotifier {

    @EventListener
    public void onOrderCreated(OrderCreatedEvent event) {
        log.info("notification: order {} created for sku={} total={} cents",
                event.orderId(), event.sku(), event.totalCents());
    }
}
