package com.avimax.central.repository;

import com.avimax.central.entity.MortalityRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface MortalityRecordRepository extends JpaRepository<MortalityRecord, Long> {
    List<MortalityRecord> findByGalponIdOrderByRecordDateDesc(Long galponId);
    boolean existsByFlockIdAndRecordDate(Long flockId, LocalDate recordDate);
}
