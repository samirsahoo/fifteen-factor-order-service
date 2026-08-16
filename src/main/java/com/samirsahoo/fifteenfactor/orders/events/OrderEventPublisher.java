package com.samirsahoo.fifteenfactor.orders.events;

/**
 * Factor 4 (Backing Services): the message queue an order-created event is
 * published to is an attached resource, addressed purely through
 * configuration. {@link InMemoryOrderEventPublisher} is wired for the
 * default/local profile so the service runs with zero infrastructure;
 * {@link RedisOrderEventPublisher} is wired for docker/prod, publishing to a
 * Redis Pub/Sub channel named in application.yml. Swapping one for the
 * other never touches OrderServiceImpl - only the active Spring profile
 * changes, exactly like re-pointing DATABASE_URL at a different database.
 */
public interface OrderEventPublisher {

    void publish(OrderCreatedEvent event);
}
