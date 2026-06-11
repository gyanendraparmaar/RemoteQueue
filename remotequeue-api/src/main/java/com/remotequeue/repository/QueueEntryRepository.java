package com.remotequeue.repository;

import com.remotequeue.entity.QueueEntry;
import com.remotequeue.enums.QueueEntryStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface QueueEntryRepository extends JpaRepository<QueueEntry, Long> {

    List<QueueEntry> findByBusinessIdAndStatusInOrderByJoinedAtAsc(
            Long businessId, List<QueueEntryStatus> statuses);

    List<QueueEntry> findByCounterIdAndStatusOrderByJoinedAtAsc(
            Long counterId, QueueEntryStatus status);

    int countByCounterIdAndStatus(Long counterId, QueueEntryStatus status);

    int countByBusinessIdAndStatus(Long businessId, QueueEntryStatus status);

    Optional<QueueEntry> findFirstByCounterIdAndStatusOrderByJoinedAtAsc(
            Long counterId, QueueEntryStatus status);

    boolean existsByCustomerIdAndBusinessIdAndStatusIn(
            Long customerId, Long businessId, List<QueueEntryStatus> statuses);

    @Query("SELECT q FROM QueueEntry q WHERE q.customer.id = :customerId AND q.status IN :statuses ORDER BY q.joinedAt DESC")
    List<QueueEntry> findActiveByCustomer(
            @Param("customerId") Long customerId,
            @Param("statuses") List<QueueEntryStatus> statuses);

    @Query("""
        SELECT q FROM QueueEntry q
        WHERE q.counter.id = :counterId
        AND q.status = 'WAITING'
        AND q.joinedAt < :joinedAt
    """)
    List<QueueEntry> findWaitingAheadOf(
            @Param("counterId") Long counterId,
            @Param("joinedAt") Instant joinedAt);

    @Query("""
        SELECT q FROM QueueEntry q
        WHERE q.business.id = :businessId
        AND q.joinedAt >= :start AND q.joinedAt < :end
    """)
    List<QueueEntry> findByBusinessAndDateRange(
            @Param("businessId") Long businessId,
            @Param("start") Instant start,
            @Param("end") Instant end);

    @Query("SELECT q FROM QueueEntry q WHERE q.status = 'WAITING' AND q.joinedAt < :cutoff")
    List<QueueEntry> findStaleEntries(@Param("cutoff") Instant cutoff);
}
