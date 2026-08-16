package com.samirsahoo.fifteenfactor.orders.events;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Default publisher: no broker required, so `./mvnw spring-boot:run` with no
 * profile active works with zero external infrastructure. Fires the event
 * on Spring's own in-JVM event bus, picked up by {@link OrderNotifier}.
 */
@Slf4j
@Component
@Profile("!docker & !prod")
@RequiredArgsConstructor
public class InMemoryOrderEventPublisher implements OrderEventPublisher {

    private final ApplicationEventPublisher applicationEventPublisher;

    @Override
    public void publish(OrderCreatedEvent event) {
        log.debug("Publishing {} via in-memory event bus (no broker configured)", event);
        applicationEventPublisher.publishEvent(event);
    }
}
