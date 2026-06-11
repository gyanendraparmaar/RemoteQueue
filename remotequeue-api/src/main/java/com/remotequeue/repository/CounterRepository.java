package com.remotequeue.repository;

import com.remotequeue.entity.Counter;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CounterRepository extends JpaRepository<Counter, Long> {

    List<Counter> findByBusinessIdAndActiveTrue(Long businessId);

    List<Counter> findByBusinessId(Long businessId);
}
