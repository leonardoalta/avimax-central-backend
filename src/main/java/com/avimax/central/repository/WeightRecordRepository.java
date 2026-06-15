package com.avimax.central.repository;

import com.avimax.central.entity.WeightRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface WeightRecordRepository extends JpaRepository<WeightRecord, Long> {
    List<WeightRecord> findByGalponIdOrderByRecordDateDesc(Long galponId);
    List<WeightRecord> findByFlockIdOrderByRecordDateDesc(Long flockId);
    List<WeightRecord> findByFlockIdAndGenderIgnoreCaseOrderByRecordDateDesc(Long flockId, String gender);
    Optional<WeightRecord> findTopByFlockIdAndGenderIgnoreCaseOrderByRecordDateDesc(Long flockId, String gender);
    List<WeightRecord> findByFlockIdAndRecordDateBetweenOrderByRecordDateDesc(Long flockId, LocalDate from, LocalDate to);
}
