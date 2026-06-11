package com.remotequeue.dto.response;

import com.remotequeue.enums.QueueEntryStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.Instant;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class LiveQueueResponse {

    private CounterResponse counter;
    private List<EntrySnapshot> entries;

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class EntrySnapshot {
        private Long entryId;
        private String tokenNumber;
        private String customerName;
        private QueueEntryStatus status;
        private Instant joinedAt;
        private Long waitingMinutes;
    }
}
