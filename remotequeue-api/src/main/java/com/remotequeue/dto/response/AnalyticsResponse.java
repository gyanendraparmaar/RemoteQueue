package com.remotequeue.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class AnalyticsResponse {
    private Integer totalServed;
    private Integer totalNoShows;
    private Integer avgWaitSeconds;
    private Double satisfactionScore;
    private List<DailyPoint> dailyData;
    private List<HourlyPoint> peakHours;

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class DailyPoint {
        private String date;
        private Integer joined;
        private Integer served;
        private Integer noShows;
        private Integer avgWaitSeconds;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class HourlyPoint {
        private Integer hour;
        private Integer count;
    }
}
