package com.samirsahoo.fifteenfactor.orders.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.boot.autoconfigure.cache.RedisCacheManagerBuilderCustomizer;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.cache.RedisCacheConfiguration;

import java.time.Duration;

/**
 * Factor 4 (Backing Services) again, this time for the cache: an in-process
 * Caffeine cache locally (nothing to attach), a shared Redis cache in
 * docker/prod (an actual attached resource other instances share). Callers
 * only ever see {@link CacheManager} - Spring Boot auto-configures the
 * Redis-backed one from {@code spring.data.redis.*} when that profile is
 * active, this class only tunes it.
 */
@Configuration
@EnableCaching
public class CacheConfig {

    @Bean
    @Profile("!docker & !prod")
    public CacheManager caffeineCacheManager() {
        CaffeineCacheManager manager = new CaffeineCacheManager("pricing");
        manager.setCaffeine(Caffeine.newBuilder()
                .expireAfterWrite(Duration.ofMinutes(5))
                .maximumSize(10_000));
        return manager;
    }

    @Bean
    @Profile("docker | prod")
    public RedisCacheManagerBuilderCustomizer redisCacheManagerBuilderCustomizer() {
        return builder -> builder.cacheDefaults(
                RedisCacheConfiguration.defaultCacheConfig().entryTtl(Duration.ofMinutes(5)));
    }
}
