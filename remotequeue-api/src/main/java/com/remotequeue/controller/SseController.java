package com.remotequeue.controller;

import com.remotequeue.entity.QueueEntry;
import com.remotequeue.exception.ResourceNotFoundException;
import com.remotequeue.repository.QueueEntryRepository;
import com.remotequeue.service.SseEmitterService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/api/queue")
@RequiredArgsConstructor
@Tag(name = "Real-time", description = "Server-Sent Events for live queue position updates")
public class SseController {

    private final SseEmitterService sseEmitterService;
    private final QueueEntryRepository queueEntryRepository;

    @GetMapping(value = "/stream/{entryId}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Operation(summary = "Stream live position updates for a queue entry (SSE)")
    public SseEmitter stream(@PathVariable Long entryId) {
        QueueEntry entry = queueEntryRepository.findById(entryId)
                .orElseThrow(() -> new ResourceNotFoundException("QueueEntry", "id", entryId));
        return sseEmitterService.createEmitter(entryId, entry.getCounter().getId());
    }
}
