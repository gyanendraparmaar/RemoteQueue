package com.remotequeue.service;

import com.remotequeue.dto.response.AnalyticsResponse;
import com.remotequeue.dto.response.TodayStatsResponse;
import com.remotequeue.entity.DailyAnalytics;
import com.remotequeue.entity.QueueEntry;
import com.remotequeue.enums.QueueEntryStatus;
import com.remotequeue.repository.DailyAnalyticsRepository;
import com.remotequeue.repository.QueueEntryRepository;
import com.remotequeue.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final DailyAnalyticsRepository analyticsRepository;
    private final QueueEntryRepository queueEntryRepository;
    private final ReviewRepository reviewRepository;

    @Transactional(readOnly = true)
    public AnalyticsResponse getAnalytics(Long businessId, LocalDate from, LocalDate to) {
        List<DailyAnalytics> data = analyticsRepository
                .findByBusinessIdAndDateBetweenOrderByDateAsc(businessId, from, to);

        int totalServed = 0;
        int totalNoShows = 0;
        long totalWaitSeconds = 0;
        int daysWithData = 0;
        Map<Integer, Integer> hourCounts = new HashMap<>();

        List<AnalyticsResponse.DailyPoint> dailyPoints = new ArrayList<>();

        for (DailyAnalytics d : data) {
            totalServed += d.getTotalServed();
            totalNoShows += d.getTotalNoShows();
            totalWaitSeconds += d.getAvgWaitSeconds();
            if (d.getTotalServed() > 0) daysWithData++;
            hourCounts.merge(d.getPeakHour(), d.getTotalServed(), Integer::sum);

            dailyPoints.add(AnalyticsResponse.DailyPoint.builder()
                    .date(d.getDate().format(DateTimeFormatter.ISO_LOCAL_DATE))
                    .joined(d.getTotalJoined())
                    .served(d.getTotalServed())
                    .noShows(d.getTotalNoShows())
                    .avgWaitSeconds(d.getAvgWaitSeconds())
                    .build());
        }

        int avgWait = daysWithData > 0 ? (int) (totalWaitSeconds / daysWithData) : 0;
        Double satisfaction = reviewRepository.getAverageRatingByBusinessId(businessId);

        List<AnalyticsResponse.HourlyPoint> peakHours = hourCounts.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(e -> AnalyticsResponse.HourlyPoint.builder()
                        .hour(e.getKey())
                        .count(e.getValue())
                        .build())
                .collect(Collectors.toList());

        return AnalyticsResponse.builder()
                .totalServed(totalServed)
                .totalNoShows(totalNoShows)
                .avgWaitSeconds(avgWait)
                .satisfactionScore(satisfaction)
                .dailyData(dailyPoints)
                .peakHours(peakHours)
                .build();
    }

    @Transactional(readOnly = true)
    public TodayStatsResponse getTodayStats(Long businessId) {
        Instant startOfDay = LocalDate.now().atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant endOfDay = startOfDay.plus(Duration.ofDays(1));

        List<QueueEntry> todayEntries = queueEntryRepository
                .findByBusinessAndDateRange(businessId, startOfDay, endOfDay);

        int totalJoined = todayEntries.size();
        int served = (int) todayEntries.stream()
                .filter(e -> e.getStatus() == QueueEntryStatus.SERVED).count();
        int waiting = (int) todayEntries.stream()
                .filter(e -> e.getStatus() == QueueEntryStatus.WAITING).count();
        int noShows = (int) todayEntries.stream()
                .filter(e -> e.getStatus() == QueueEntryStatus.NO_SHOW).count();

        int avgWait = 0;
        List<QueueEntry> servedEntries = todayEntries.stream()
                .filter(e -> e.getStatus() == QueueEntryStatus.SERVED && e.getServedAt() != null)
                .toList();

        if (!servedEntries.isEmpty()) {
            long totalMinutes = servedEntries.stream()
                    .mapToLong(e -> Duration.between(e.getJoinedAt(), e.getServedAt()).toMinutes())
                    .sum();
            avgWait = (int) (totalMinutes / servedEntries.size());
        }

        return TodayStatsResponse.builder()
                .totalJoinedToday(totalJoined)
                .totalServed(served)
                .totalWaiting(waiting)
                .noShows(noShows)
                .avgWaitMinutes(avgWait)
                .build();
    }
}
