package com.avimax.central.repository;

import com.avimax.central.entity.ActuatorProgrammingSync;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.List;

public interface ActuatorProgrammingSyncRepository extends JpaRepository<ActuatorProgrammingSync, Long> {

    @Query("""
            SELECT s FROM ActuatorProgrammingSync s
            WHERE s.status = :status
              AND s.sentAt < :cutoff
              AND s.appliedAt IS NULL
              AND (s.retryCount IS NULL OR s.retryCount < :maxRetries)
            ORDER BY s.sentAt ASC
            """)
    List<ActuatorProgrammingSync> findRetryableSentConfigs(
            @Param("status") String status,
            @Param("cutoff") OffsetDateTime cutoff,
            @Param("maxRetries") int maxRetries);
}
