package com.remotequeue.dto.response;

import com.remotequeue.enums.QueueEntryStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class QueuePositionResponse {
    private Long entryId;
    private String tokenNumber;
    private Integer position;
    private Integer totalInQueue;
    private Integer estimatedWaitMinutes;
    private QueueEntryStatus status;
    private String counterName;
    private String businessName;
}
