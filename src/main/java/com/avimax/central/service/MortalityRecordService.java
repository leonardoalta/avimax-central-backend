package com.avimax.central.service;

import com.avimax.central.dto.MortalityRecordDto;
import com.avimax.central.entity.Flock;
import com.avimax.central.entity.MortalityRecord;
import com.avimax.central.repository.MortalityRecordRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

@Service
@Transactional
public class MortalityRecordService {
    private final MortalityRecordRepository repository;
    private final GalponService galponService;
    private final FlockService flockService;

    public MortalityRecordService(MortalityRecordRepository repository, GalponService galponService, FlockService flockService) {
        this.repository = repository;
        this.galponService = galponService;
        this.flockService = flockService;
    }

    public MortalityRecord create(Long galponId, MortalityRecordDto dto) {
        galponService.findById(galponId)
                .orElseThrow(() -> new IllegalArgumentException("Galpón no encontrado: " + galponId));

        Flock flock = flockService.getActiveByGalpon(galponId)
                .orElseThrow(() -> new IllegalArgumentException("No hay parvada activa para el galpón " + galponId));

        int male = dto.getMaleCount() == null ? 0 : dto.getMaleCount();
        int female = dto.getFemaleCount() == null ? 0 : dto.getFemaleCount();
        int total = male + female;

        LocalDate today = LocalDate.now();

        if (repository.existsByFlockIdAndRecordDate(flock.getId(), today)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe un registro de mortalidad para esta parvada en la fecha actual");
        }

        int ageDays = 0;
        if (flock.getStartedAt() != null) {
            ageDays = (int) java.time.temporal.ChronoUnit.DAYS.between(
                    flock.getStartedAt().toLocalDate(), today);
        }

        MortalityRecord r = MortalityRecord.builder()
                .galponId(galponId)
                .flockId(flock.getId())
                .recordDate(today)
                .ageDays(ageDays)
                .maleCount(male)
                .femaleCount(female)
                .totalCount(total)
                .observations(dto.getObservations())
                .origin("CENTRAL")
                .syncStatus("PENDING")
                .createdAt(OffsetDateTime.now())
                .build();

        return repository.save(r);
    }

    public List<MortalityRecord> listByGalpon(Long galponId) {
        galponService.findById(galponId).orElseThrow(() -> new IllegalArgumentException("Galpon not found"));
        return repository.findByGalponIdOrderByRecordDateDesc(galponId);
    }
}
