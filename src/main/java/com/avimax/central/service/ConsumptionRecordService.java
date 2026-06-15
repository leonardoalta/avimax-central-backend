package com.avimax.central.service;

import com.avimax.central.dto.ConsumptionRecordDto;
import com.avimax.central.entity.ConsumptionRecord;
import com.avimax.central.entity.Flock;
import com.avimax.central.entity.Galpon;
import com.avimax.central.repository.FlockRepository;
import com.avimax.central.repository.ConsumptionRecordRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

@Service
@Transactional
public class ConsumptionRecordService {
    private final ConsumptionRecordRepository repository;
    private final GalponService galponService;
    private final FlockService flockService;
    private final FlockRepository flockRepository;

    public ConsumptionRecordService(ConsumptionRecordRepository repository, GalponService galponService, FlockService flockService, FlockRepository flockRepository) {
        this.repository = repository;
        this.galponService = galponService;
        this.flockService = flockService;
        this.flockRepository = flockRepository;
    }

    public ConsumptionRecord create(Long galponId, ConsumptionRecordDto dto) {
        Galpon galpon = galponService.findById(galponId).orElseThrow(() -> new IllegalArgumentException("Galpon not found"));

        Long flockId = dto.getFlockId();
        if (flockId == null) {
            Flock flock = flockService.getActiveByGalpon(galponId).orElseThrow(() -> new IllegalArgumentException("No active flock for galpon"));
            flockId = flock.getId();
        } else {
            Flock flock = flockRepository.findById(flockId).orElseThrow(() -> new IllegalArgumentException("Flock not found"));
            if (!flock.getGalponId().equals(galponId)) {
                throw new IllegalArgumentException("Flock does not belong to galpon");
            }
        }

        ConsumptionRecord r = ConsumptionRecord.builder()
                .galponId(galponId)
                .flockId(flockId)
                .consumptionDate(dto.getConsumptionDate())
                .waterLiters(dto.getWaterLiters())
                .foodKg(dto.getFoodKg())
                .origin("CENTRAL")
                .syncStatus("PENDING")
                .createdAt(OffsetDateTime.now())
                .build();

        return repository.save(r);
    }

    public List<ConsumptionRecord> listByGalpon(Long galponId) {
        galponService.findById(galponId).orElseThrow(() -> new IllegalArgumentException("Galpon not found"));
        return repository.findByGalponIdOrderByConsumptionDateDesc(galponId);
    }
}
