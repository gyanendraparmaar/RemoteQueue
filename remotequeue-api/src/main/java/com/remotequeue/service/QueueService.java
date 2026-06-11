package com.remotequeue.service;

import com.remotequeue.dto.response.*;
import com.remotequeue.entity.*;
import com.remotequeue.enums.QueueEntryStatus;
import com.remotequeue.exception.BusinessException;
import com.remotequeue.exception.QueueException;
import com.remotequeue.exception.ResourceNotFoundException;
import com.remotequeue.redis.RedisMessagePublisher;
import com.remotequeue.redis.RedisQueueManager;
import com.remotequeue.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Duration;
import java.time.Instant;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class QueueService {

    private final QueueEntryRepository queueEntryRepository;
    private final BusinessRepository businessRepository;
    private final CounterRepository counterRepository;
    private final StaffAssignmentRepository staffAssignmentRepository;
    private final RedisQueueManager queueManager;
    private final RedisMessagePublisher publisher;
    private final SseEmitterService sseEmitterService;

    @Transactional
    public QueueTokenResponse joinQueue(Long customerId, Long businessId, Long counterId) {
        Business business = businessRepository.findById(businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Business", "id", businessId));

        if (!business.isActive()) {
            throw new QueueException("This business is currently not accepting customers");
        }

        Counter counter = counterRepository.findById(counterId)
                .orElseThrow(() -> new ResourceNotFoundException("Counter", "id", counterId));

        if (!counter.isActive()) {
            throw new QueueException("This counter is not active");
        }

        List<QueueEntryStatus> activeStatuses = List.of(
                QueueEntryStatus.WAITING, QueueEntryStatus.CALLED, QueueEntryStatus.SERVING);

        if (queueEntryRepository.existsByCustomerIdAndBusinessIdAndStatusIn(customerId, businessId, activeStatuses)) {
            throw new QueueException("You are already in a queue at this business", HttpStatus.CONFLICT);
        }

        long currentLength = queueManager.getQueueLength(counterId);
        if (currentLength >= counter.getMaxCapacity()) {
            throw new QueueException("Queue is full. Please try again later.", HttpStatus.SERVICE_UNAVAILABLE);
        }

        long tokenSeq = queueManager.generateTokenNumber(businessId);
        String tokenNumber = String.format("%s-%03d", counter.getName().charAt(0), tokenSeq);
        int position = (int) currentLength + 1;
        int eta = position * counter.getAvgServiceTimeMinutes();

        QueueEntry entry = QueueEntry.builder()
                .business(business)
                .counter(counter)
                .customer(com.remotequeue.entity.User.builder().id(customerId).build())
                .tokenNumber(tokenNumber)
                .status(QueueEntryStatus.WAITING)
                .joinedAt(Instant.now())
                .positionWhenJoined(position)
                .estimatedWaitMinutes(eta)
                .build();

        entry = queueEntryRepository.save(entry);
        queueManager.addToQueue(counterId, entry.getId(), entry.getJoinedAt());

        broadcastPositionUpdates(counterId, counter.getName(), business.getName());

        return QueueTokenResponse.builder()
                .entryId(entry.getId())
                .tokenNumber(tokenNumber)
                .position(position)
                .estimatedWaitMinutes(eta)
                .counterName(counter.getName())
                .businessName(business.getName())
                .build();
    }

    @Transactional(readOnly = true)
    public QueuePositionResponse getPosition(Long entryId) {
        QueueEntry entry = queueEntryRepository.findById(entryId)
                .orElseThrow(() -> new ResourceNotFoundException("QueueEntry", "id", entryId));

        Long position = queueManager.getPosition(entry.getCounter().getId(), entryId);
        int totalInQueue = (int) queueManager.getQueueLength(entry.getCounter().getId());
        int eta = position != null
                ? (int) (position * entry.getCounter().getAvgServiceTimeMinutes())
                : 0;

        return QueuePositionResponse.builder()
                .entryId(entry.getId())
                .tokenNumber(entry.getTokenNumber())
                .position(position != null ? position.intValue() : null)
                .totalInQueue(totalInQueue)
                .estimatedWaitMinutes(eta)
                .status(entry.getStatus())
                .counterName(entry.getCounter().getName())
                .businessName(entry.getBusiness().getName())
                .build();
    }

    @Transactional
    public void leaveQueue(Long customerId, Long entryId) {
        QueueEntry entry = queueEntryRepository.findById(entryId)
                .orElseThrow(() -> new ResourceNotFoundException("QueueEntry", "id", entryId));

        if (!entry.getCustomer().getId().equals(customerId)) {
            throw new BusinessException("This is not your queue entry", HttpStatus.FORBIDDEN);
        }

        if (entry.getStatus() != QueueEntryStatus.WAITING) {
            throw new QueueException("Can only leave while in WAITING status");
        }

        entry.setStatus(QueueEntryStatus.CANCELLED);
        queueEntryRepository.save(entry);
        queueManager.removeFromQueue(entry.getCounter().getId(), entryId);

        broadcastPositionUpdates(
                entry.getCounter().getId(),
                entry.getCounter().getName(),
                entry.getBusiness().getName());
    }

    @Transactional
    public QueuePositionResponse callNext(Long staffUserId, Long businessId, Long counterId) {
        verifyStaffAccess(staffUserId, businessId);

        Counter counter = counterRepository.findById(counterId)
                .orElseThrow(() -> new ResourceNotFoundException("Counter", "id", counterId));

        String nextId = queueManager.getNextEntryId(counterId);
        if (nextId == null) {
            throw new QueueException("Queue is empty");
        }

        QueueEntry entry = queueEntryRepository.findById(Long.parseLong(nextId))
                .orElseThrow(() -> new QueueException("Queue entry not found in database"));

        entry.setStatus(QueueEntryStatus.CALLED);
        entry.setCalledAt(Instant.now());
        queueEntryRepository.save(entry);

        queueManager.removeFromQueue(counterId, entry.getId());
        sseEmitterService.sendCalledEvent(entry.getId(), counter.getName());

        broadcastPositionUpdates(counterId, counter.getName(), entry.getBusiness().getName());

        return QueuePositionResponse.builder()
                .entryId(entry.getId())
                .tokenNumber(entry.getTokenNumber())
                .status(QueueEntryStatus.CALLED)
                .counterName(counter.getName())
                .businessName(entry.getBusiness().getName())
                .build();
    }

    @Transactional
    public void markServed(Long staffUserId, Long entryId) {
        QueueEntry entry = queueEntryRepository.findById(entryId)
                .orElseThrow(() -> new ResourceNotFoundException("QueueEntry", "id", entryId));

        verifyStaffAccess(staffUserId, entry.getBusiness().getId());

        entry.setStatus(QueueEntryStatus.SERVED);
        entry.setServedAt(Instant.now());
        queueEntryRepository.save(entry);

        if (entry.getCalledAt() != null) {
            long serviceSeconds = Duration.between(entry.getCalledAt(), entry.getServedAt()).getSeconds();
            int serviceMinutes = Math.max(1, (int) (serviceSeconds / 60));
            Counter counter = entry.getCounter();
            int newAvg = (counter.getAvgServiceTimeMinutes() + serviceMinutes) / 2;
            counter.setAvgServiceTimeMinutes(newAvg);
            counterRepository.save(counter);
            queueManager.cacheEta(counter.getId(), newAvg);
        }

        sseEmitterService.sendCompletedEvent(entry.getId());
    }

    @Transactional
    public void markNoShow(Long staffUserId, Long entryId) {
        QueueEntry entry = queueEntryRepository.findById(entryId)
                .orElseThrow(() -> new ResourceNotFoundException("QueueEntry", "id", entryId));

        verifyStaffAccess(staffUserId, entry.getBusiness().getId());

        entry.setStatus(QueueEntryStatus.NO_SHOW);
        entry.setServedAt(Instant.now());
        queueEntryRepository.save(entry);

        queueManager.removeFromQueue(entry.getCounter().getId(), entry.getId());
        sseEmitterService.sendCompletedEvent(entry.getId());
    }

    @Transactional(readOnly = true)
    public List<LiveQueueResponse> getLiveQueue(Long staffUserId, Long businessId) {
        verifyStaffAccess(staffUserId, businessId);

        List<Counter> counters = counterRepository.findByBusinessIdAndActiveTrue(businessId);
        List<LiveQueueResponse> result = new ArrayList<>();

        for (Counter counter : counters) {
            List<QueueEntry> waiting = queueEntryRepository
                    .findByCounterIdAndStatusOrderByJoinedAtAsc(counter.getId(), QueueEntryStatus.WAITING);

            List<LiveQueueResponse.EntrySnapshot> snapshots = waiting.stream()
                    .map(e -> LiveQueueResponse.EntrySnapshot.builder()
                            .entryId(e.getId())
                            .tokenNumber(e.getTokenNumber())
                            .customerName(e.getCustomer().getName())
                            .status(e.getStatus())
                            .joinedAt(e.getJoinedAt())
                            .waitingMinutes(Duration.between(e.getJoinedAt(), Instant.now()).toMinutes())
                            .build())
                    .toList();

            result.add(LiveQueueResponse.builder()
                    .counter(CounterResponse.from(counter, snapshots.size()))
                    .entries(snapshots)
                    .build());
        }

        return result;
    }

    @Transactional(readOnly = true)
    public List<QueuePositionResponse> getMyActiveQueues(Long customerId) {
        List<QueueEntryStatus> activeStatuses = List.of(
                QueueEntryStatus.WAITING, QueueEntryStatus.CALLED, QueueEntryStatus.SERVING);

        return queueEntryRepository.findActiveByCustomer(customerId, activeStatuses).stream()
                .map(entry -> {
                    Long position = queueManager.getPosition(entry.getCounter().getId(), entry.getId());
                    int total = (int) queueManager.getQueueLength(entry.getCounter().getId());
                    int eta = position != null
                            ? (int) (position * entry.getCounter().getAvgServiceTimeMinutes())
                            : 0;
                    return QueuePositionResponse.builder()
                            .entryId(entry.getId())
                            .tokenNumber(entry.getTokenNumber())
                            .position(position != null ? position.intValue() : null)
                            .totalInQueue(total)
                            .estimatedWaitMinutes(eta)
                            .status(entry.getStatus())
                            .counterName(entry.getCounter().getName())
                            .businessName(entry.getBusiness().getName())
                            .build();
                })
                .toList();
    }

    @Async
    protected void broadcastPositionUpdates(Long counterId, String counterName, String businessName) {
        Set<Long> entryIds = sseEmitterService.getEntryIdsForCounter(counterId);
        int totalInQueue = (int) queueManager.getQueueLength(counterId);

        for (Long eid : entryIds) {
            Long pos = queueManager.getPosition(counterId, eid);
            if (pos == null) continue;

            QueuePositionResponse update = QueuePositionResponse.builder()
                    .entryId(eid)
                    .position(pos.intValue())
                    .totalInQueue(totalInQueue)
                    .status(QueueEntryStatus.WAITING)
                    .counterName(counterName)
                    .businessName(businessName)
                    .build();

            sseEmitterService.sendPositionUpdate(eid, update);
        }
    }

    private void verifyStaffAccess(Long userId, Long businessId) {
        Business business = businessRepository.findById(businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Business", "id", businessId));

        boolean isOwner = business.getOwner().getId().equals(userId);
        boolean isStaff = staffAssignmentRepository.existsByUserIdAndBusinessId(userId, businessId);

        if (!isOwner && !isStaff) {
            throw new BusinessException("You do not have access to this business", HttpStatus.FORBIDDEN);
        }
    }
}
