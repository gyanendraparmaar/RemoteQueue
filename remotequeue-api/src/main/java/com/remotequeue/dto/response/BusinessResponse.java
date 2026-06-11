package com.remotequeue.dto.response;

import com.remotequeue.entity.Business;
import com.remotequeue.enums.BusinessType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.Instant;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class BusinessResponse {
    private Long id;
    private String name;
    private BusinessType type;
    private String description;
    private String address;
    private String city;
    private Double latitude;
    private Double longitude;
    private String phone;
    private String operatingHours;
    private boolean active;
    private String imageUrl;
    private Double averageRating;
    private Integer totalReviews;
    private Instant createdAt;
    private List<CounterResponse> counters;

    public static BusinessResponse from(Business b) {
        return BusinessResponse.builder()
                .id(b.getId())
                .name(b.getName())
                .type(b.getType())
                .description(b.getDescription())
                .address(b.getAddress())
                .city(b.getCity())
                .latitude(b.getLatitude())
                .longitude(b.getLongitude())
                .phone(b.getPhone())
                .operatingHours(b.getOperatingHours())
                .active(b.isActive())
                .imageUrl(b.getImageUrl())
                .averageRating(b.getAverageRating())
                .totalReviews(b.getTotalReviews())
                .createdAt(b.getCreatedAt())
                .build();
    }

    public static BusinessResponse from(Business b, List<CounterResponse> counters) {
        BusinessResponse resp = from(b);
        resp.setCounters(counters);
        return resp;
    }
}
