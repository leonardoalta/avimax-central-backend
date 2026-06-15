package com.avimax.central.repository;

import com.avimax.central.entity.BombaProgrammingHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BombaProgrammingHistoryRepository extends JpaRepository<BombaProgrammingHistory, Long> {
    List<BombaProgrammingHistory> findByActuatorIdOrderByChangedAtDesc(Long actuatorId);
}
