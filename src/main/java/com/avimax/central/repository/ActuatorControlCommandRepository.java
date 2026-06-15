package com.avimax.central.repository;

import com.avimax.central.entity.ActuatorControlCommand;
import com.avimax.central.enums.CommandStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.List;

public interface ActuatorControlCommandRepository extends JpaRepository<ActuatorControlCommand, Long> {

    List<ActuatorControlCommand> findByGalponIdAndStatus(Long galponId, CommandStatus status);

    @Query("""
            SELECT c FROM ActuatorControlCommand c
            WHERE c.status = :status
              AND c.dispatchedAt < :cutoff
              AND c.executedAt IS NULL
              AND (c.retryCount IS NULL OR c.retryCount < :maxRetries)
            ORDER BY c.dispatchedAt ASC
            """)
    List<ActuatorControlCommand> findRetryableSentCommands(
            @Param("status") CommandStatus status,
            @Param("cutoff") OffsetDateTime cutoff,
            @Param("maxRetries") int maxRetries);
}
