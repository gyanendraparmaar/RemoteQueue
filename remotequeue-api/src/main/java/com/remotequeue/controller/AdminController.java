package com.remotequeue.controller;

import com.remotequeue.dto.response.ApiResponse;
import com.remotequeue.repository.BusinessRepository;
import com.remotequeue.repository.QueueEntryRepository;
import com.remotequeue.repository.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@Tag(name = "Admin", description = "Platform-wide admin endpoints (ADMIN role required)")
public class AdminController {

    private final UserRepository userRepository;
    private final BusinessRepository businessRepository;
    private final QueueEntryRepository queueEntryRepository;

    @GetMapping("/platform-stats")
    @Operation(summary = "Get platform-wide statistics")
    public ResponseEntity<ApiResponse<Map<String, Object>>> platformStats() {
        Map<String, Object> stats = Map.of(
                "totalUsers", userRepository.count(),
                "totalBusinesses", businessRepository.count(),
                "totalQueueEntries", queueEntryRepository.count()
        );
        return ResponseEntity.ok(ApiResponse.ok(stats));
    }
}
