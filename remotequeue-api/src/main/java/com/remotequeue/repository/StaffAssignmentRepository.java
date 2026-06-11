package com.remotequeue.repository;

import com.remotequeue.entity.StaffAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface StaffAssignmentRepository extends JpaRepository<StaffAssignment, Long> {

    Optional<StaffAssignment> findByUserIdAndBusinessId(Long userId, Long businessId);

    List<StaffAssignment> findByBusinessId(Long businessId);

    boolean existsByUserIdAndBusinessId(Long userId, Long businessId);
}
