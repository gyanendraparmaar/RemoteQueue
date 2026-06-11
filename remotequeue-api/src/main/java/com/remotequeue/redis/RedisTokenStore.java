package com.remotequeue.redis;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import java.util.concurrent.TimeUnit;

/**
 * Stores JWT refresh tokens in Redis with TTL.
 * Key pattern: refresh:{userId}:{tokenId}
 */
@Component
@RequiredArgsConstructor
public class RedisTokenStore {

    private final StringRedisTemplate redis;

    private static final String REFRESH_KEY = "refresh:%d:%s";

    public void storeRefreshToken(Long userId, String tokenId, long expirationMs) {
        String key = String.format(REFRESH_KEY, userId, tokenId);
        redis.opsForValue().set(key, "valid", expirationMs, TimeUnit.MILLISECONDS);
    }

    public boolean isRefreshTokenValid(Long userId, String tokenId) {
        String key = String.format(REFRESH_KEY, userId, tokenId);
        return Boolean.TRUE.equals(redis.hasKey(key));
    }

    public void deleteRefreshToken(Long userId, String tokenId) {
        String key = String.format(REFRESH_KEY, userId, tokenId);
        redis.delete(key);
    }
}
