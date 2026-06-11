package com.remotequeue.repository;

import com.remotequeue.entity.Business;
import com.remotequeue.enums.BusinessType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface BusinessRepository extends JpaRepository<Business, Long> {

    @Query("SELECT b FROM Business b LEFT JOIN FETCH b.counters WHERE b.id = :id")
    Optional<Business> findByIdWithCounters(@Param("id") Long id);

    List<Business> findByOwnerId(Long ownerId);

    @Query("""
        SELECT b FROM Business b
        WHERE b.active = true
        AND (:city IS NULL OR LOWER(b.city) = LOWER(:city))
        AND (:type IS NULL OR b.type = :type)
        ORDER BY b.averageRating DESC
    """)
    Page<Business> findActiveBusinesses(
            @Param("city") String city,
            @Param("type") BusinessType type,
            Pageable pageable
    );

    @Query("SELECT b FROM Business b WHERE b.active = true ORDER BY b.averageRating DESC")
    List<Business> findTopBusinesses(Pageable pageable);
}
