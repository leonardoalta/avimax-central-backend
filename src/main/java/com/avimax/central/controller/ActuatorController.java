package com.avimax.central.controller;

import com.avimax.central.dto.ExtractorProgrammingDto;
import com.avimax.central.entity.Extractor;
import com.avimax.central.entity.ExtractorProgramming;
import com.avimax.central.entity.ExtractorProgrammingHistory;
import com.avimax.central.repository.ExtractorProgrammingHistoryRepository;
import com.avimax.central.repository.ExtractorRepository;
import com.avimax.central.service.ActuatorProgrammingService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/galpones/{galponId}")
public class ActuatorController {
    private final ExtractorRepository extractorRepository;
    private final ActuatorProgrammingService programmingService;
    private final ExtractorProgrammingHistoryRepository historyRepository;

    public ActuatorController(ExtractorRepository extractorRepository, ActuatorProgrammingService programmingService, ExtractorProgrammingHistoryRepository historyRepository) {
        this.extractorRepository = extractorRepository;
        this.programmingService = programmingService;
        this.historyRepository = historyRepository;
    }

    @GetMapping("/actuadores")
    public ResponseEntity<?> listActuadores(@PathVariable Long galponId) {
        List<Extractor> extractors = extractorRepository.findByGalponId(galponId);
        return ResponseEntity.ok(extractors);
    }

    @PostMapping("/extractors")
    public ResponseEntity<Extractor> createExtractor(@PathVariable Long galponId, @RequestBody Extractor e) {
        e.setGalponId(galponId);
        Extractor created = extractorRepository.save(e);
        return ResponseEntity.created(URI.create("/api/galpones/"+galponId+"/extractors/"+created.getId())).body(created);
    }

    @GetMapping("/extractors")
    public ResponseEntity<List<Extractor>> listExtractors(@PathVariable Long galponId) {
        return ResponseEntity.ok(extractorRepository.findByGalponId(galponId));
    }

    @PutMapping("/extractors/{extractorId}/programming")
    public ResponseEntity<List<ExtractorProgramming>> updateExtractorProgramming(@PathVariable Long galponId, @PathVariable Long extractorId, @Validated @RequestBody ExtractorProgrammingDto dto) {
        return ResponseEntity.ok(programmingService.updateProgramming(galponId, extractorId, dto));
    }

    @GetMapping("/extractors/{extractorId}/history")
    public ResponseEntity<List<ExtractorProgrammingHistory>> getExtractorHistory(@PathVariable Long galponId, @PathVariable Long extractorId) {
        return ResponseEntity.ok(historyRepository.findByActuatorIdOrderByChangedAtDesc(extractorId));
    }
}
