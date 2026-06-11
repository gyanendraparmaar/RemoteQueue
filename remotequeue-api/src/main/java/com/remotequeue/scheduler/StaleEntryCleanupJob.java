package com.remotequeue.scheduler;

import com.remotequeue.entity.QueueEntry;
import com.remotequeue.enums.QueueEntryStatus;
import com.remotequeue.redis.RedisQueueManager;
import com.remotequeue.repository.QueueEntryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class StaleEntryCleanupJob {

    private final QueueEntryRepository queueEntryRepository;
    private final RedisQueueManager queueManager;

    @Value("${app.queue.stale-entry-timeout-minutes:60}")
    private int staleTimeoutMinutes;

    @Scheduled(fixedRate = 300_000)
    @Transactional
    public void cleanupStaleEntries() {
        Instant cutoff = Instant.now().minus(staleTimeoutMinutes, ChronoUnit.MINUTES);
        List<QueueEntry> staleEntries = queueEntryRepository.findStaleEntries(cutoff);

        if (staleEntries.isEmpty()) return;

        log.info("Cleaning up {} stale queue entries", staleEntries.size());

        for (QueueEntry entry : staleEntries) {
            entry.setStatus(QueueEntryStatus.NO_SHOW);
            entry.setServedAt(Instant.now());
            queueEntryRepository.save(entry);
            queueManager.removeFromQueue(entry.getCounter().getId(), entry.getId());
        }
    }
}
