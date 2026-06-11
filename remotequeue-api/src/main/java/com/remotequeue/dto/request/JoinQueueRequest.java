package com.remotequeue.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class JoinQueueRequest {

    @NotNull(message = "Counter ID is required")
    private Long counterId;
}
