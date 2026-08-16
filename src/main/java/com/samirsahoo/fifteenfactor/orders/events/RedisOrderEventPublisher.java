package com.samirsahoo.fifteenfactor.orders.events;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

/**
 * Publishes to a Redis Pub/Sub channel instead of the in-JVM bus. This is
 * the same {@link OrderEventPublisher} contract, so OrderServiceImpl and
 * OrderController are completely unaware which implementation is active -
 * only application-docker.yml / application-prod.yml differ.
 */
@Slf4j
@Component
@Profile("docker | prod")
@RequiredArgsConstructor
public class RedisOrderEventPublisher implements OrderEventPublisher {

    private static final String CHANNEL = "orders.created";

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    @Override
    @SneakyThrows
    public void publish(OrderCreatedEvent event) {
        String payload = objectMapper.writeValueAsString(event);
        log.debug("Publishing to Redis channel '{}': {}", CHANNEL, payload);
        redisTemplate.convertAndSend(CHANNEL, payload);
    }
}
