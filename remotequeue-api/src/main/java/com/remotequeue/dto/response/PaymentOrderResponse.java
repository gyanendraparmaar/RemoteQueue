package com.remotequeue.dto.response;

import com.remotequeue.entity.PaymentOrder;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class PaymentOrderResponse {
    private Long id;
    private String razorpayOrderId;
    private Integer amountPaise;
    private String currency;
    private String status;
    private String razorpayKeyId;

    public static PaymentOrderResponse from(PaymentOrder order, String keyId) {
        return PaymentOrderResponse.builder()
                .id(order.getId())
                .razorpayOrderId(order.getRazorpayOrderId())
                .amountPaise(order.getAmountPaise())
                .currency(order.getCurrency())
                .status(order.getStatus())
                .razorpayKeyId(keyId)
                .build();
    }
}
