package com.relatos.users.service;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Optional;

@Service
public class OpaqueTokenStoreService {
    private static final String PREFIX = "phantom:";

    private final StringRedisTemplate redisTemplate;

    public OpaqueTokenStoreService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void store(String opaqueToken, String jwt, Duration ttl) {
        redisTemplate.opsForValue().set(key(opaqueToken), jwt, ttl);
    }

    public Optional<String> findJwt(String opaqueToken) {
        return Optional.ofNullable(redisTemplate.opsForValue().get(key(opaqueToken)));
    }

    public void remove(String opaqueToken) {
        redisTemplate.delete(key(opaqueToken));
    }

    private String key(String opaqueToken) {
        return PREFIX + opaqueToken;
    }
}
