package com.avimax.central.repository;

import com.avimax.central.entity.ConsumptionRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ConsumptionRecordRepository extends JpaRepository<ConsumptionRecord, Long> {
    List<ConsumptionRecord> findByGalponIdOrderByConsumptionDateDesc(Long galponId);
}
