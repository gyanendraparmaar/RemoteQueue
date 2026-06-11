package com.remotequeue.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateCounterRequest {

    @NotBlank(message = "Counter name is required")
    private String name;

    @Min(value = 1, message = "Service time must be at least 1 minute")
    @Max(value = 120, message = "Service time max 120 minutes")
    private Integer avgServiceTimeMinutes = 10;

    @Min(value = 1, message = "Capacity must be at least 1")
    @Max(value = 500, message = "Capacity max 500")
    private Integer maxCapacity = 50;
}
