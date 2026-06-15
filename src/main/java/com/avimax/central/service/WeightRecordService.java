package com.avimax.central.service;

import com.avimax.central.dto.WeightRecordDto;
import com.avimax.central.entity.Flock;
import com.avimax.central.entity.WeightRecord;
import com.avimax.central.repository.FlockRepository;
import com.avimax.central.repository.WeightRecordRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class WeightRecordService {
    private static final String NO_ACTIVE_FLOCK = "No hay parvada activa para el galpón ";

    private final WeightRecordRepository repository;
    private final GalponService galponService;
    private final FlockService flockService;
    private final FlockRepository flockRepository;

    public WeightRecordService(WeightRecordRepository repository, GalponService galponService, FlockService flockService, FlockRepository flockRepository) {
        this.repository = repository;
        this.galponService = galponService;
        this.flockService = flockService;
        this.flockRepository = flockRepository;
    }

    public WeightRecord create(Long galponId, WeightRecordDto dto) {
        galponService.findById(galponId)
                .orElseThrow(() -> new IllegalArgumentException("Galpón no encontrado: " + galponId));

        Long flockId = dto.getFlockId();
        Flock flock;
        if (flockId == null) {
            flock = flockService.getActiveByGalpon(galponId)
                    .orElseThrow(() -> new IllegalArgumentException(NO_ACTIVE_FLOCK + galponId));
            flockId = flock.getId();
        } else {
            flock = flockRepository.findById(flockId)
                    .orElseThrow(() -> new IllegalArgumentException("Parvada no encontrada: " + dto.getFlockId()));
            if (!flock.getGalponId().equals(galponId)) {
                throw new IllegalArgumentException("La parvada " + flockId + " no pertenece al galpón " + galponId);
            }
        }

        LocalDate recordDate = dto.getRecordDate() != null ? dto.getRecordDate() : LocalDate.now();

        int ageDays;
        if (dto.getAge() != null) {
            ageDays = dto.getAge();
        } else if (flock.getStartedAt() != null) {
            ageDays = (int) ChronoUnit.DAYS.between(flock.getStartedAt().toLocalDate(), recordDate);
        } else {
            ageDays = 0;
        }

        WeightRecord r = WeightRecord.builder()
                .galponId(galponId)
                .flockId(flockId)
                .sampledBirdsCount(dto.getSampledBirdsCount())
                .averageWeight(dto.getAverageWeight())
                .ageDays(ageDays)
                .recordDate(recordDate)
                .gender(dto.getGender())
                .location(dto.getLocation())
                .origin("CENTRAL")
                .syncStatus("PENDING")
                .createdAt(OffsetDateTime.now())
                .build();

        return repository.save(r);
    }

    public List<WeightRecord> listByGalpon(Long galponId) {
        galponService.findById(galponId)
                .orElseThrow(() -> new IllegalArgumentException("Galpón no encontrado: " + galponId));
        return repository.findByGalponIdOrderByRecordDateDesc(galponId);
    }

    public List<WeightRecord> listByFlock(Long galponId, Long flockId) {
        validateFlockOwnership(galponId, flockId);
        return repository.findByFlockIdOrderByRecordDateDesc(flockId);
    }

    public List<WeightRecord> listByFlockAndGender(Long galponId, Long flockId, String gender) {
        validateFlockOwnership(galponId, flockId);
        return repository.findByFlockIdAndGenderIgnoreCaseOrderByRecordDateDesc(flockId, gender);
    }

    public Optional<WeightRecord> latestByFlockAndGender(Long galponId, Long flockId, String gender) {
        validateFlockOwnership(galponId, flockId);
        return repository.findTopByFlockIdAndGenderIgnoreCaseOrderByRecordDateDesc(flockId, gender);
    }

    public Optional<WeightRecord> latestActiveMale(Long galponId) {
        Flock flock = flockService.getActiveByGalpon(galponId)
                .orElseThrow(() -> new IllegalArgumentException(NO_ACTIVE_FLOCK + galponId));
        return repository.findTopByFlockIdAndGenderIgnoreCaseOrderByRecordDateDesc(flock.getId(), "MALE");
    }

    public Optional<WeightRecord> latestActiveFemale(Long galponId) {
        Flock flock = flockService.getActiveByGalpon(galponId)
                .orElseThrow(() -> new IllegalArgumentException(NO_ACTIVE_FLOCK + galponId));
        return repository.findTopByFlockIdAndGenderIgnoreCaseOrderByRecordDateDesc(flock.getId(), "FEMALE");
    }

    public List<WeightRecord> listByFlockAndDateRange(Long galponId, Long flockId, LocalDate from, LocalDate to) {
        validateFlockOwnership(galponId, flockId);
        return repository.findByFlockIdAndRecordDateBetweenOrderByRecordDateDesc(flockId, from, to);
    }

    private void validateFlockOwnership(Long galponId, Long flockId) {
        Flock flock = flockRepository.findById(flockId)
                .orElseThrow(() -> new IllegalArgumentException("Parvada no encontrada: " + flockId));
        if (!flock.getGalponId().equals(galponId)) {
            throw new IllegalArgumentException("La parvada " + flockId + " no pertenece al galpón " + galponId);
        }
    }
}
