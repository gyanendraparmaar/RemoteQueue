package com.remotequeue.dto.response;

import com.remotequeue.entity.Counter;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CounterResponse {
    private Long id;
    private String name;
    private boolean active;
    private Integer avgServiceTimeMinutes;
    private Integer maxCapacity;
    private Integer currentQueueLength;

    public static CounterResponse from(Counter counter) {
        return CounterResponse.builder()
                .id(counter.getId())
                .name(counter.getName())
                .active(counter.isActive())
                .avgServiceTimeMinutes(counter.getAvgServiceTimeMinutes())
                .maxCapacity(counter.getMaxCapacity())
                .build();
    }

    public static CounterResponse from(Counter counter, int queueLength) {
        CounterResponse resp = from(counter);
        resp.setCurrentQueueLength(queueLength);
        return resp;
    }
}
