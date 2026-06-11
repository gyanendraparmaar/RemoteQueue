package com.remotequeue.controller;

import com.remotequeue.dto.request.CreatePaymentRequest;
import com.remotequeue.dto.request.VerifyPaymentRequest;
import com.remotequeue.dto.response.ApiResponse;
import com.remotequeue.dto.response.PaymentOrderResponse;
import com.remotequeue.dto.response.QueueTokenResponse;
import com.remotequeue.security.UserPrincipal;
import com.remotequeue.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@Tag(name = "Payments", description = "Priority queue via Razorpay payment")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/create-order")
    @Operation(summary = "Create a Razorpay order for priority queue")
    public ResponseEntity<ApiResponse<PaymentOrderResponse>> createOrder(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody CreatePaymentRequest request) {
        PaymentOrderResponse resp = paymentService.createOrder(principal.getId(), request);
        return ResponseEntity.ok(ApiResponse.ok("Payment order created", resp));
    }

    @PostMapping("/verify")
    @Operation(summary = "Verify payment and join priority queue")
    public ResponseEntity<ApiResponse<QueueTokenResponse>> verify(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody VerifyPaymentRequest request) {
        QueueTokenResponse token = paymentService.verifyAndJoinPriority(principal.getId(), request);
        return ResponseEntity.ok(ApiResponse.ok("Payment verified — you've joined the priority queue!", token));
    }
}
