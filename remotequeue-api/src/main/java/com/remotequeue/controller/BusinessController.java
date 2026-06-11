package com.remotequeue.controller;

import com.remotequeue.dto.request.*;
import com.remotequeue.dto.response.*;
import com.remotequeue.enums.BusinessType;
import com.remotequeue.security.UserPrincipal;
import com.remotequeue.service.BusinessService;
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
import java.util.List;

@RestController
@RequestMapping("/api/businesses")
@RequiredArgsConstructor
@Tag(name = "Businesses", description = "Business management and browsing")
public class BusinessController {

    private final BusinessService businessService;

    @PostMapping
    @Operation(summary = "Register a new business (owner only)")
    public ResponseEntity<ApiResponse<BusinessResponse>> create(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody CreateBusinessRequest request) {
        BusinessResponse resp = businessService.createBusiness(principal.getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Business created", resp));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update business details (owner only)")
    public ResponseEntity<ApiResponse<BusinessResponse>> update(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long id,
            @Valid @RequestBody UpdateBusinessRequest request) {
        BusinessResponse resp = businessService.updateBusiness(principal.getId(), id, request);
        return ResponseEntity.ok(ApiResponse.ok(resp));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get business details with counters")
    public ResponseEntity<ApiResponse<BusinessResponse>> get(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(businessService.getBusiness(id)));
    }

    @GetMapping("/{id}/public")
    @Operation(summary = "Get public business details (no auth required)")
    public ResponseEntity<ApiResponse<BusinessResponse>> getPublic(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(businessService.getBusiness(id)));
    }

    @GetMapping("/browse")
    @Operation(summary = "Browse businesses with live queue info (public)")
    public ResponseEntity<ApiResponse<Page<BusinessBrowseResponse>>> browse(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) BusinessType type,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(businessService.browseBusinesses(city, type, pageable)));
    }

    @GetMapping("/mine")
    @Operation(summary = "Get my businesses (owner only)")
    public ResponseEntity<ApiResponse<List<BusinessResponse>>> myBusinesses(
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok(businessService.getMyBusinesses(principal.getId())));
    }

    @PostMapping("/{id}/counters")
    @Operation(summary = "Add a counter to a business (owner only)")
    public ResponseEntity<ApiResponse<CounterResponse>> addCounter(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long id,
            @Valid @RequestBody CreateCounterRequest request) {
        CounterResponse resp = businessService.addCounter(principal.getId(), id, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(resp));
    }

    @PostMapping("/{id}/staff")
    @Operation(summary = "Invite a staff member (owner only)")
    public ResponseEntity<ApiResponse<Void>> inviteStaff(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long id,
            @Valid @RequestBody InviteStaffRequest request) {
        businessService.inviteStaff(principal.getId(), id, request);
        return ResponseEntity.ok(ApiResponse.ok("Staff member invited successfully"));
    }
}
