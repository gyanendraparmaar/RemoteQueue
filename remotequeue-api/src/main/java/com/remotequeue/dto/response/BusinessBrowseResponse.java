package com.remotequeue.dto.response;

import com.remotequeue.entity.Business;
import com.remotequeue.enums.BusinessType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class BusinessBrowseResponse {
    private Long id;
    private String name;
    private BusinessType type;
    private String city;
    private String address;
    private String imageUrl;
    private Double averageRating;
    private Integer totalReviews;
    private Integer liveQueueCount;
    private Integer estimatedWaitMinutes;

    public static BusinessBrowseResponse from(Business b, int queueCount, int etaMinutes) {
        return BusinessBrowseResponse.builder()
                .id(b.getId())
                .name(b.getName())
                .type(b.getType())
                .city(b.getCity())
                .address(b.getAddress())
                .imageUrl(b.getImageUrl())
                .averageRating(b.getAverageRating())
                .totalReviews(b.getTotalReviews())
                .liveQueueCount(queueCount)
                .estimatedWaitMinutes(etaMinutes)
                .build();
    }
}
