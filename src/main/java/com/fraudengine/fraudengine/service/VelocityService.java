package com.fraudengine.fraudengine.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class VelocityService {
    private static final Logger log = LoggerFactory.getLogger(VelocityService.class);
    private final StringRedisTemplate redis;

    public VelocityService(StringRedisTemplate redis) {
        this.redis = redis;
    }

    public long increment(String customerId) {
        return incrementKey("fraud:velocity:" + customerId);
    }

    public long incrementKey(String key) {
        try {
            Long count = redis.opsForValue().increment(key);
            redis.expire(key, Duration.ofMinutes(10));
            return count == null ? 0 : count;
        } catch (RuntimeException ex) {
            log.warn("Redis unavailable; velocity check skipped for key {}", key, ex);
            return 0;
        }
    }
}
