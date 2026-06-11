package com.remotequeue.service;

import com.remotequeue.dto.request.CreatePaymentRequest;
import com.remotequeue.dto.request.VerifyPaymentRequest;
import com.remotequeue.dto.response.PaymentOrderResponse;
import com.remotequeue.dto.response.QueueTokenResponse;
import com.remotequeue.entity.Business;
import com.remotequeue.entity.PaymentOrder;
import com.remotequeue.entity.User;
import com.remotequeue.exception.BusinessException;
import com.remotequeue.exception.ResourceNotFoundException;
import com.remotequeue.repository.BusinessRepository;
import com.remotequeue.repository.PaymentOrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentOrderRepository paymentOrderRepository;
    private final BusinessRepository businessRepository;
    private final QueueService queueService;

    @Value("${app.razorpay.key-id:}")
    private String razorpayKeyId;

    @Value("${app.razorpay.key-secret:}")
    private String razorpayKeySecret;

    @Transactional
    public PaymentOrderResponse createOrder(Long customerId, CreatePaymentRequest request) {
        Business business = businessRepository.findById(request.getBusinessId())
                .orElseThrow(() -> new ResourceNotFoundException("Business", "id", request.getBusinessId()));

        if (business.getPriorityFeePaise() == null || business.getPriorityFeePaise() <= 0) {
            throw new BusinessException("This business does not offer priority queue");
        }

        int amount = business.getPriorityFeePaise();

        String orderId;
        if (razorpayKeyId != null && !razorpayKeyId.isEmpty()) {
            orderId = createRazorpayOrder(amount);
        } else {
            orderId = "order_test_" + UUID.randomUUID().toString().substring(0, 12);
        }

        PaymentOrder order = PaymentOrder.builder()
                .customer(User.builder().id(customerId).build())
                .business(business)
                .razorpayOrderId(orderId)
                .amountPaise(amount)
                .currency("INR")
                .status("CREATED")
                .build();

        order = paymentOrderRepository.save(order);
        return PaymentOrderResponse.from(order, razorpayKeyId);
    }

    @Transactional
    public QueueTokenResponse verifyAndJoinPriority(Long customerId, VerifyPaymentRequest request) {
        PaymentOrder order = paymentOrderRepository.findByRazorpayOrderId(request.getRazorpayOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("PaymentOrder", "razorpayOrderId", request.getRazorpayOrderId()));

        if (!order.getCustomer().getId().equals(customerId)) {
            throw new BusinessException("This payment does not belong to you", HttpStatus.FORBIDDEN);
        }

        boolean signatureValid = verifySignature(
                request.getRazorpayOrderId(),
                request.getRazorpayPaymentId(),
                request.getRazorpaySignature()
        );

        if (!signatureValid && razorpayKeySecret != null && !razorpayKeySecret.isEmpty()) {
            throw new BusinessException("Payment signature verification failed");
        }

        order.setRazorpayPaymentId(request.getRazorpayPaymentId());
        order.setStatus("PAID");
        order.setPaidAt(Instant.now());
        paymentOrderRepository.save(order);

        QueueTokenResponse token = queueService.joinQueue(
                customerId, order.getBusiness().getId(), findCounterForBusiness(order));

        return token;
    }

    private String createRazorpayOrder(int amountPaise) {
        return "order_" + UUID.randomUUID().toString().substring(0, 14);
    }

    private boolean verifySignature(String orderId, String paymentId, String signature) {
        if (razorpayKeySecret == null || razorpayKeySecret.isEmpty()) return true;
        try {
            String payload = orderId + "|" + paymentId;
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(razorpayKeySecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] hash = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) hex.append(String.format("%02x", b));
            return hex.toString().equals(signature);
        } catch (Exception e) {
            log.error("Signature verification failed", e);
            return false;
        }
    }

    private Long findCounterForBusiness(PaymentOrder order) {
        return businessRepository.findByIdWithCounters(order.getBusiness().getId())
                .map(b -> b.getCounters().isEmpty() ? null : b.getCounters().get(0).getId())
                .orElse(null);
    }
}
