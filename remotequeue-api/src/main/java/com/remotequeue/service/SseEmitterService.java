package com.remotequeue.service;

import com.remotequeue.dto.response.QueuePositionResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;

@Slf4j
@Service
@RequiredArgsConstructor
public class SseEmitterService {

    private final ObjectMapper objectMapper;

    private final Map<Long, SseEmitter> entryEmitters = new ConcurrentHashMap<>();
    private final Map<Long, Set<Long>> counterEntries = new ConcurrentHashMap<>();

    public SseEmitter createEmitter(Long entryId, Long counterId) {
        SseEmitter emitter = new SseEmitter(300_000L);

        entryEmitters.put(entryId, emitter);
        counterEntries.computeIfAbsent(counterId, k -> new CopyOnWriteArraySet<>()).add(entryId);

        Runnable cleanup = () -> {
            entryEmitters.remove(entryId);
            Set<Long> entries = counterEntries.get(counterId);
            if (entries != null) {
                entries.remove(entryId);
                if (entries.isEmpty()) counterEntries.remove(counterId);
            }
        };

        emitter.onCompletion(cleanup);
        emitter.onTimeout(cleanup);
        emitter.onError(e -> cleanup.run());

        return emitter;
    }

    public void sendPositionUpdate(Long entryId, QueuePositionResponse position) {
        SseEmitter emitter = entryEmitters.get(entryId);
        if (emitter == null) return;

        try {
            String json = objectMapper.writeValueAsString(position);
            emitter.send(SseEmitter.event().name("position").data(json));
        } catch (IOException e) {
            entryEmitters.remove(entryId);
            log.debug("Removed dead SSE emitter for entry {}", entryId);
        }
    }

    public void sendCalledEvent(Long entryId, String counterName) {
        SseEmitter emitter = entryEmitters.get(entryId);
        if (emitter == null) return;

        try {
            emitter.send(SseEmitter.event().name("called")
                    .data("{\"message\":\"Your turn! Head to " + counterName + "\"}"));
        } catch (IOException e) {
            entryEmitters.remove(entryId);
        }
    }

    public void sendCompletedEvent(Long entryId) {
        SseEmitter emitter = entryEmitters.get(entryId);
        if (emitter == null) return;

        try {
            emitter.send(SseEmitter.event().name("completed")
                    .data("{\"message\":\"Service completed. Thank you!\"}"));
            emitter.complete();
        } catch (IOException e) {
            entryEmitters.remove(entryId);
        }
    }

    public Set<Long> getEntryIdsForCounter(Long counterId) {
        return counterEntries.getOrDefault(counterId, Set.of());
    }
}
