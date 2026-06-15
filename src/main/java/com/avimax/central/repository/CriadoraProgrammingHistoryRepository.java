package com.avimax.central.repository;

import com.avimax.central.entity.CriadoraProgrammingHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CriadoraProgrammingHistoryRepository extends JpaRepository<CriadoraProgrammingHistory, Long> {
    List<CriadoraProgrammingHistory> findByActuatorIdOrderByChangedAtDesc(Long actuatorId);
}
