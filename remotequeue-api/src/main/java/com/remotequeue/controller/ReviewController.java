package com.remotequeue.controller;

import com.remotequeue.dto.request.CreateReviewRequest;
import com.remotequeue.dto.response.ApiResponse;
import com.remotequeue.dto.response.ReviewResponse;
import com.remotequeue.security.UserPrincipal;
import com.remotequeue.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
@Tag(name = "Reviews", description = "Rate and review businesses after being served")
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping
    @Operation(summary = "Submit a review after being served")
    public ResponseEntity<ApiResponse<ReviewResponse>> create(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody CreateReviewRequest request) {
        ReviewResponse resp = reviewService.createReview(principal.getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Review submitted", resp));
    }

    @GetMapping("/businesses/{businessId}")
    @Operation(summary = "Get reviews for a business")
    public ResponseEntity<ApiResponse<Page<ReviewResponse>>> getBusinessReviews(
            @PathVariable Long businessId,
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(reviewService.getBusinessReviews(businessId, pageable)));
    }
}
