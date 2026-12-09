package ru.urfu.hotel.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;

/** Пункт 3 ДЗ 2 — лимит: не больше limit операций за window для одного ключа. */
@Component
public class RateLimiter {

    private static final Logger log = LoggerFactory.getLogger(RateLimiter.class);
    private static final String PREFIX = "rate:";

    private final StringRedisTemplate redis;

    public RateLimiter(StringRedisTemplate redis) {
        this.redis = redis;
    }

    /**
     * SET rate:&lt;key&gt; 1 NX EX &lt;window&gt;, затем INCR.
     * Ключ исчезает сам по TTL.
     */
    public boolean tryAcquire(String key, int limit, Duration window) {
        String fullKey = PREFIX + key;
        Boolean created = redis.opsForValue().setIfAbsent(fullKey, "1", window);
        long attempts = Boolean.TRUE.equals(created) ? 1 : redis.opsForValue().increment(fullKey);
        if (attempts > limit) {
            log.warn(">>> лимит {} исчерпан: {} попыток за {} с (лимит {})",
                    key, attempts, window.toSeconds(), limit);
            return false;
        }
        return true;
    }
}
