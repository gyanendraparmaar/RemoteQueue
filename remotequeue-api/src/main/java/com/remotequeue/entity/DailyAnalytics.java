package com.remotequeue.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "daily_analytics",
       uniqueConstraints = @UniqueConstraint(columnNames = {"business_id", "counter_id", "date"}))
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class DailyAnalytics {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "business_id", nullable = false)
    private Business business;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "counter_id")
    private Counter counter;

    @Column(nullable = false)
    private LocalDate date;

    @Builder.Default
    @Column(name = "total_joined")
    private Integer totalJoined = 0;

    @Builder.Default
    @Column(name = "total_served")
    private Integer totalServed = 0;

    @Builder.Default
    @Column(name = "total_no_shows")
    private Integer totalNoShows = 0;

    @Builder.Default
    @Column(name = "avg_wait_seconds")
    private Integer avgWaitSeconds = 0;

    @Builder.Default
    @Column(name = "peak_hour")
    private Integer peakHour = 0;
}
