package com.avimax.central.repository;

import com.avimax.central.entity.SensorReading;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.OffsetDateTime;
import java.util.List;

public interface SensorReadingRepository extends JpaRepository<SensorReading, Long>, JpaSpecificationExecutor<SensorReading> {
    List<SensorReading> findByGalponIdAndRecordedAtBetween(Long galponId, OffsetDateTime start, OffsetDateTime end);
    java.util.Optional<SensorReading> findTopByGalponIdOrderByRecordedAtDesc(Long galponId);
}
