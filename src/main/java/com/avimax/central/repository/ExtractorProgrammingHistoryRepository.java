package com.avimax.central.repository;

import com.avimax.central.entity.ExtractorProgrammingHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExtractorProgrammingHistoryRepository extends JpaRepository<ExtractorProgrammingHistory, Long> {
    List<ExtractorProgrammingHistory> findByActuatorIdOrderByChangedAtDesc(Long actuatorId);
}
