package com.remotequeue.redis;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

/**
 * Publishes queue mutation events to Redis Pub/Sub channels.
 * Channel pattern: queue:updates:{businessId}
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RedisMessagePublisher {

    private final StringRedisTemplate redis;

    private static final String CHANNEL_PATTERN = "queue:updates:%d";

    public void publishRemoteQueuedate(Long businessId, String eventJson) {
        String channel = String.format(CHANNEL_PATTERN, businessId);
        redis.convertAndSend(channel, eventJson);
        log.debug("Published queue update to channel {}", channel);
    }
}
