package com.remotequeue.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "counters")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class Counter {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "business_id", nullable = false)
    private Business business;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(name = "is_active")
    @Builder.Default
    private boolean active = true;

    @Column(name = "avg_service_time_minutes")
    @Builder.Default
    private Integer avgServiceTimeMinutes = 10;

    @Column(name = "max_capacity")
    @Builder.Default
    private Integer maxCapacity = 50;
}
