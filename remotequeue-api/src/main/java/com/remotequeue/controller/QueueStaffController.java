package com.remotequeue.controller;

import com.remotequeue.dto.response.ApiResponse;
import com.remotequeue.dto.response.LiveQueueResponse;
import com.remotequeue.dto.response.QueuePositionResponse;
import com.remotequeue.dto.response.TodayStatsResponse;
import com.remotequeue.security.UserPrincipal;
import com.remotequeue.service.AnalyticsService;
import com.remotequeue.service.QueueService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/staff")
@RequiredArgsConstructor
@Tag(name = "Queue — Staff", description = "Call next, mark served, view live queue")
public class QueueStaffController {

    private final QueueService queueService;
    private final AnalyticsService analyticsService;

    @GetMapping("/businesses/{businessId}/queue")
    @Operation(summary = "View live queue for all counters")
    public ResponseEntity<ApiResponse<List<LiveQueueResponse>>> liveQueue(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long businessId) {
        return ResponseEntity.ok(ApiResponse.ok(queueService.getLiveQueue(principal.getId(), businessId)));
    }

    @PostMapping("/businesses/{businessId}/counters/{counterId}/call-next")
    @Operation(summary = "Call the next customer in queue")
    public ResponseEntity<ApiResponse<QueuePositionResponse>> callNext(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long businessId,
            @PathVariable Long counterId) {
        QueuePositionResponse resp = queueService.callNext(principal.getId(), businessId, counterId);
        return ResponseEntity.ok(ApiResponse.ok("Customer called", resp));
    }

    @PostMapping("/entries/{entryId}/serve")
    @Operation(summary = "Mark customer as served")
    public ResponseEntity<ApiResponse<Void>> markServed(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long entryId) {
        queueService.markServed(principal.getId(), entryId);
        return ResponseEntity.ok(ApiResponse.ok("Customer marked as served"));
    }

    @PostMapping("/entries/{entryId}/no-show")
    @Operation(summary = "Mark customer as no-show")
    public ResponseEntity<ApiResponse<Void>> markNoShow(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long entryId) {
        queueService.markNoShow(principal.getId(), entryId);
        return ResponseEntity.ok(ApiResponse.ok("Customer marked as no-show"));
    }

    @GetMapping("/businesses/{businessId}/today-stats")
    @Operation(summary = "Get today's queue statistics")
    public ResponseEntity<ApiResponse<TodayStatsResponse>> todayStats(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long businessId) {
        return ResponseEntity.ok(ApiResponse.ok(analyticsService.getTodayStats(businessId)));
    }
}
