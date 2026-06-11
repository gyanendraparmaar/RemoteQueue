package com.remotequeue.controller;

import com.remotequeue.dto.request.JoinQueueRequest;
import com.remotequeue.dto.response.ApiResponse;
import com.remotequeue.dto.response.QueuePositionResponse;
import com.remotequeue.dto.response.QueueTokenResponse;
import com.remotequeue.security.UserPrincipal;
import com.remotequeue.service.QueueService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/queue")
@RequiredArgsConstructor
@Tag(name = "Queue — Customer", description = "Join queues, check position, leave")
public class QueueCustomerController {

    private final QueueService queueService;

    @PostMapping("/join/{businessId}")
    @Operation(summary = "Join a queue at a business")
    public ResponseEntity<ApiResponse<QueueTokenResponse>> join(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long businessId,
            @Valid @RequestBody JoinQueueRequest request) {
        QueueTokenResponse token = queueService.joinQueue(principal.getId(), businessId, request.getCounterId());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("You've joined the queue!", token));
    }

    @GetMapping("/position/{entryId}")
    @Operation(summary = "Get current position and ETA")
    public ResponseEntity<ApiResponse<QueuePositionResponse>> position(@PathVariable Long entryId) {
        return ResponseEntity.ok(ApiResponse.ok(queueService.getPosition(entryId)));
    }

    @DeleteMapping("/{entryId}")
    @Operation(summary = "Leave a queue")
    public ResponseEntity<ApiResponse<Void>> leave(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long entryId) {
        queueService.leaveQueue(principal.getId(), entryId);
        return ResponseEntity.ok(ApiResponse.ok("You have left the queue"));
    }

    @GetMapping("/my-active")
    @Operation(summary = "Get my active queue entries")
    public ResponseEntity<ApiResponse<List<QueuePositionResponse>>> myActive(
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok(queueService.getMyActiveQueues(principal.getId())));
    }
}
