package com.samirsahoo.fifteenfactor.orders.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.samirsahoo.fifteenfactor.orders.events.RedisOrderEventSubscriber;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;

/**
 * Wires the Redis-backed side of factor 4's message queue: only active in
 * docker/prod, where an actual Redis instance is attached via
 * spring.data.redis.* configuration.
 */
@Configuration
@Profile("docker | prod")
public class RedisEventingConfig {

    private static final String CHANNEL = "orders.created";

    @Bean
    public RedisMessageListenerContainer redisMessageListenerContainer(
            RedisConnectionFactory connectionFactory, ObjectMapper objectMapper) {
        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
        container.setConnectionFactory(connectionFactory);
        container.addMessageListener(new RedisOrderEventSubscriber(objectMapper), new ChannelTopic(CHANNEL));
        return container;
    }
}
