package com.samirsahoo.fifteenfactor.orders.events;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;

/**
 * Simulates a separate, independently deployable consumer service reading
 * off the attached message queue - the same role {@code OrderNotifier}
 * plays locally, but this time the event genuinely crossed a process
 * boundary through Redis rather than an in-JVM listener.
 */
@Slf4j
public class RedisOrderEventSubscriber implements MessageListener {

    private final ObjectMapper objectMapper;

    public RedisOrderEventSubscriber(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public void onMessage(Message message, byte[] pattern) {
        try {
            OrderCreatedEvent event = objectMapper.readValue(message.getBody(), OrderCreatedEvent.class);
            log.info("notification (via Redis): order {} created for sku={} total={} cents",
                    event.orderId(), event.sku(), event.totalCents());
        } catch (Exception e) {
            log.warn("Failed to deserialize order event from Redis", e);
        }
    }
}
