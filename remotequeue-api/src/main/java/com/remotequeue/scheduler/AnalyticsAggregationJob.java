package com.remotequeue.scheduler;

import com.remotequeue.entity.Business;
import com.remotequeue.entity.Counter;
import com.remotequeue.entity.DailyAnalytics;
import com.remotequeue.entity.QueueEntry;
import com.remotequeue.enums.QueueEntryStatus;
import com.remotequeue.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class AnalyticsAggregationJob {

    private final BusinessRepository businessRepository;
    private final CounterRepository counterRepository;
    private final QueueEntryRepository queueEntryRepository;
    private final DailyAnalyticsRepository analyticsRepository;

    @Scheduled(cron = "0 5 0 * * *")
    @Transactional
    public void aggregateYesterday() {
        LocalDate yesterday = LocalDate.now().minusDays(1);
        Instant start = yesterday.atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant end = yesterday.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant();

        log.info("Aggregating analytics for {}", yesterday);

        List<Business> businesses = businessRepository.findAll();
        for (Business business : businesses) {
            List<QueueEntry> entries = queueEntryRepository
                    .findByBusinessAndDateRange(business.getId(), start, end);

            if (entries.isEmpty()) continue;

            List<Counter> counters = counterRepository.findByBusinessId(business.getId());
            for (Counter counter : counters) {
                List<QueueEntry> counterEntries = entries.stream()
                        .filter(e -> e.getCounter().getId().equals(counter.getId()))
                        .toList();

                if (counterEntries.isEmpty()) continue;

                int joined = counterEntries.size();
                int served = (int) counterEntries.stream()
                        .filter(e -> e.getStatus() == QueueEntryStatus.SERVED).count();
                int noShows = (int) counterEntries.stream()
                        .filter(e -> e.getStatus() == QueueEntryStatus.NO_SHOW).count();

                int avgWaitSec = 0;
                List<QueueEntry> servedList = counterEntries.stream()
                        .filter(e -> e.getStatus() == QueueEntryStatus.SERVED && e.getServedAt() != null)
                        .toList();

                if (!servedList.isEmpty()) {
                    long totalSec = servedList.stream()
                            .mapToLong(e -> Duration.between(e.getJoinedAt(), e.getServedAt()).getSeconds())
                            .sum();
                    avgWaitSec = (int) (totalSec / servedList.size());
                }

                Map<Integer, Long> hourCounts = counterEntries.stream()
                        .collect(Collectors.groupingBy(
                                e -> e.getJoinedAt().atZone(ZoneOffset.UTC).getHour(),
                                Collectors.counting()));

                int peakHour = hourCounts.entrySet().stream()
                        .max(Map.Entry.comparingByValue())
                        .map(Map.Entry::getKey)
                        .orElse(0);

                DailyAnalytics analytics = analyticsRepository
                        .findByBusinessIdAndCounterIdAndDate(business.getId(), counter.getId(), yesterday)
                        .orElse(DailyAnalytics.builder()
                                .business(business)
                                .counter(counter)
                                .date(yesterday)
                                .build());

                analytics.setTotalJoined(joined);
                analytics.setTotalServed(served);
                analytics.setTotalNoShows(noShows);
                analytics.setAvgWaitSeconds(avgWaitSec);
                analytics.setPeakHour(peakHour);

                analyticsRepository.save(analytics);
            }
        }

        log.info("Analytics aggregation complete for {}", yesterday);
    }
}
