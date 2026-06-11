package com.remotequeue.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class QueueTokenResponse {
    private Long entryId;
    private String tokenNumber;
    private Integer position;
    private Integer estimatedWaitMinutes;
    private String counterName;
    private String businessName;
}
