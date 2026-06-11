package com.remotequeue.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class TodayStatsResponse {
    private Integer totalServed;
    private Integer totalWaiting;
    private Integer avgWaitMinutes;
    private Integer noShows;
    private Integer totalJoinedToday;
}
