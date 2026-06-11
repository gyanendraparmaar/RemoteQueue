package com.remotequeue.repository;

import com.remotequeue.entity.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    Page<Review> findByBusinessIdOrderByCreatedAtDesc(Long businessId, Pageable pageable);

    boolean existsByCustomerIdAndQueueEntryId(Long customerId, Long queueEntryId);

    @Query("SELECT COALESCE(AVG(r.rating), 0) FROM Review r WHERE r.business.id = :businessId")
    Double getAverageRatingByBusinessId(@Param("businessId") Long businessId);

    int countByBusinessId(Long businessId);
}
