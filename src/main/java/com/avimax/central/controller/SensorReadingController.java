package com.avimax.central.controller;

import com.avimax.central.dto.PagedResponse;
import com.avimax.central.dto.SensorReadingFilter;
import com.avimax.central.entity.SensorReading;
import com.avimax.central.service.SensorReadingService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.OffsetDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/galpones/{galponId}/lecturas")
public class SensorReadingController {
    private final SensorReadingService service;

    public SensorReadingController(SensorReadingService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<PagedResponse<SensorReading>> list(
            @PathVariable Long galponId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime start,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime end,
            @RequestParam(required = false) String variable,
            @RequestParam(required = false) Long gatewayId,
            @RequestParam(required = false) String gatewayCode,
            @RequestParam(required = false) Long sensorId,
            @RequestParam(required = false) String sensor,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "100") int size,
            @RequestParam(defaultValue = "recordedAt,desc") String sort) {

        SensorReadingFilter filter = new SensorReadingFilter(start, end, variable, gatewayId, gatewayCode, sensorId, sensor);
        Pageable pageable = PageRequest.of(page, size, parseSort(sort));
        Page<SensorReading> result = service.findFiltered(galponId, filter, pageable);
        return ResponseEntity.ok(PagedResponse.of(result));
    }

    @GetMapping("/recent")
    public ResponseEntity<List<SensorReading>> recent(
            @PathVariable Long galponId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime start,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime end) {
        if (start == null) start = OffsetDateTime.now().minusDays(1);
        if (end == null) end = OffsetDateTime.now();
        return ResponseEntity.ok(service.findRange(galponId, start, end));
    }

    @GetMapping("/latest")
    public ResponseEntity<SensorReading> latest(@PathVariable Long galponId) {
        SensorReading reading = service.findLatest(galponId);
        return reading == null ? ResponseEntity.noContent().build() : ResponseEntity.ok(reading);
    }

    private static Sort parseSort(String sortParam) {
        String[] parts = sortParam.split(",");
        String field = parts[0].trim();
        Sort.Direction dir = parts.length > 1 && "asc".equalsIgnoreCase(parts[1].trim())
                ? Sort.Direction.ASC : Sort.Direction.DESC;
        Sort.Order primary = new Sort.Order(dir, field);
        if ("id".equals(field)) {
            return Sort.by(primary);
        }
        return Sort.by(primary, Sort.Order.desc("id"));
    }
}
