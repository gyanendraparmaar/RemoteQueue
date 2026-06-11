package com.remotequeue.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreatePaymentRequest {

    @NotNull(message = "Business ID is required")
    private Long businessId;

    @NotNull(message = "Counter ID is required")
    private Long counterId;
}
