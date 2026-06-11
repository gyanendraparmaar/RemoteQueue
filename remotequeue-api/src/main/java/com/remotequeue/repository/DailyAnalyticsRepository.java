package com.remotequeue.repository;

import com.remotequeue.entity.DailyAnalytics;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface DailyAnalyticsRepository extends JpaRepository<DailyAnalytics, Long> {

    List<DailyAnalytics> findByBusinessIdAndDateBetweenOrderByDateAsc(
            Long businessId, LocalDate from, LocalDate to);

    Optional<DailyAnalytics> findByBusinessIdAndCounterIdAndDate(
            Long businessId, Long counterId, LocalDate date);
}
