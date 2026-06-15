package com.avimax.central.controller;

import com.avimax.central.dto.ConsumptionRecordDto;
import com.avimax.central.dto.MortalityRecordDto;
import com.avimax.central.dto.WeightRecordDto;
import com.avimax.central.entity.ConsumptionRecord;
import com.avimax.central.entity.MortalityRecord;
import com.avimax.central.entity.WeightRecord;
import com.avimax.central.service.ConsumptionRecordService;
import com.avimax.central.service.MortalityRecordService;
import com.avimax.central.service.WeightRecordService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/galpones/{galponId}")
public class ProductiveRecordsController {
    private final MortalityRecordService mortalityService;
    private final WeightRecordService weightService;
    private final ConsumptionRecordService consumptionService;

    public ProductiveRecordsController(MortalityRecordService mortalityService, WeightRecordService weightService, ConsumptionRecordService consumptionService) {
        this.mortalityService = mortalityService;
        this.weightService = weightService;
        this.consumptionService = consumptionService;
    }

    @PostMapping("/mortality")
    public ResponseEntity<MortalityRecord> createMortality(@PathVariable Long galponId, @Validated @RequestBody MortalityRecordDto dto) {
        MortalityRecord created = mortalityService.create(galponId, dto);
        return ResponseEntity.created(URI.create("/api/galpones/"+galponId+"/mortality/"+created.getId())).body(created);
    }

    @GetMapping("/mortality")
    public ResponseEntity<List<MortalityRecord>> listMortality(@PathVariable Long galponId) {
        return ResponseEntity.ok(mortalityService.listByGalpon(galponId));
    }

    @PostMapping("/weight")
    public ResponseEntity<WeightRecord> createWeight(@PathVariable Long galponId, @Validated @RequestBody WeightRecordDto dto) {
        WeightRecord created = weightService.create(galponId, dto);
        return ResponseEntity.created(URI.create("/api/galpones/"+galponId+"/weight/"+created.getId())).body(created);
    }

    @GetMapping("/weight")
    public ResponseEntity<List<WeightRecord>> listWeight(@PathVariable Long galponId) {
        return ResponseEntity.ok(weightService.listByGalpon(galponId));
    }

    @GetMapping("/weight/flock/{flockId}")
    public ResponseEntity<List<WeightRecord>> listWeightByFlock(
            @PathVariable Long galponId,
            @PathVariable Long flockId) {
        return ResponseEntity.ok(weightService.listByFlock(galponId, flockId));
    }

    @GetMapping("/weight/flock/{flockId}/gender/{gender}")
    public ResponseEntity<List<WeightRecord>> listWeightByFlockAndGender(
            @PathVariable Long galponId,
            @PathVariable Long flockId,
            @PathVariable String gender) {
        return ResponseEntity.ok(weightService.listByFlockAndGender(galponId, flockId, gender));
    }

    @GetMapping("/weight/flock/{flockId}/latest/gender/{gender}")
    public ResponseEntity<WeightRecord> latestWeightByFlockAndGender(
            @PathVariable Long galponId,
            @PathVariable Long flockId,
            @PathVariable String gender) {
        return weightService.latestByFlockAndGender(galponId, flockId, gender)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.noContent().build());
    }

    @GetMapping("/weight/latest/male")
    public ResponseEntity<WeightRecord> latestMaleWeight(@PathVariable Long galponId) {
        return weightService.latestActiveMale(galponId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.noContent().build());
    }

    @GetMapping("/weight/latest/female")
    public ResponseEntity<WeightRecord> latestFemaleWeight(@PathVariable Long galponId) {
        return weightService.latestActiveFemale(galponId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.noContent().build());
    }

    @GetMapping("/weight/flock/{flockId}/range")
    public ResponseEntity<List<WeightRecord>> listWeightByDateRange(
            @PathVariable Long galponId,
            @PathVariable Long flockId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseEntity.ok(weightService.listByFlockAndDateRange(galponId, flockId, from, to));
    }

    @PostMapping("/consumption")
    public ResponseEntity<ConsumptionRecord> createConsumption(@PathVariable Long galponId, @Validated @RequestBody ConsumptionRecordDto dto) {
        ConsumptionRecord created = consumptionService.create(galponId, dto);
        return ResponseEntity.created(URI.create("/api/galpones/"+galponId+"/consumption/"+created.getId())).body(created);
    }

    @GetMapping("/consumption")
    public ResponseEntity<List<ConsumptionRecord>> listConsumption(@PathVariable Long galponId) {
        return ResponseEntity.ok(consumptionService.listByGalpon(galponId));
    }
}
