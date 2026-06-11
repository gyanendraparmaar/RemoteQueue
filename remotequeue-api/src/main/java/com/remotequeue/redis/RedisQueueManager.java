package com.remotequeue.redis;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * Manages live queue state in Redis using sorted sets.
 * Key pattern: queue:{counterId}  —  score = joinedAt epoch millis, value = entryId
 */
@Component
@RequiredArgsConstructor
public class RedisQueueManager {

    private final StringRedisTemplate redis;

    private static final String QUEUE_KEY = "queue:%d";
    private static final String TOKEN_KEY = "token:%d:%s";
    private static final String ETA_KEY = "eta:%d";

    public void addToQueue(Long counterId, Long entryId, Instant joinedAt) {
        String key = String.format(QUEUE_KEY, counterId);
        redis.opsForZSet().add(key, entryId.toString(), joinedAt.toEpochMilli());
    }

    public void removeFromQueue(Long counterId, Long entryId) {
        String key = String.format(QUEUE_KEY, counterId);
        redis.opsForZSet().remove(key, entryId.toString());
    }

    public Long getPosition(Long counterId, Long entryId) {
        String key = String.format(QUEUE_KEY, counterId);
        Long rank = redis.opsForZSet().rank(key, entryId.toString());
        return rank != null ? rank + 1 : null;
    }

    public long getQueueLength(Long counterId) {
        String key = String.format(QUEUE_KEY, counterId);
        Long size = redis.opsForZSet().zCard(key);
        return size != null ? size : 0;
    }

    public String getNextEntryId(Long counterId) {
        String key = String.format(QUEUE_KEY, counterId);
        Set<String> result = redis.opsForZSet().range(key, 0, 0);
        return (result != null && !result.isEmpty()) ? result.iterator().next() : null;
    }

    public Set<String> getAllEntryIds(Long counterId) {
        String key = String.format(QUEUE_KEY, counterId);
        return redis.opsForZSet().range(key, 0, -1);
    }

    /**
     * Atomic daily token generator.
     * Returns next token number for a business on the current date.
     */
    public long generateTokenNumber(Long businessId) {
        String date = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        String key = String.format(TOKEN_KEY, businessId, date);
        Long seq = redis.opsForValue().increment(key);
        if (seq != null && seq == 1) {
            redis.expire(key, 48, TimeUnit.HOURS);
        }
        return seq != null ? seq : 1;
    }

    public void cacheEta(Long counterId, int minutes) {
        String key = String.format(ETA_KEY, counterId);
        redis.opsForValue().set(key, String.valueOf(minutes), 5, TimeUnit.MINUTES);
    }

    public Integer getCachedEta(Long counterId) {
        String key = String.format(ETA_KEY, counterId);
        String val = redis.opsForValue().get(key);
        return val != null ? Integer.parseInt(val) : null;
    }
}
