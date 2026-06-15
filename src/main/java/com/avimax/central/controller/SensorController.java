package com.avimax.central.controller;

import com.avimax.central.dto.SensorRequestDto;
import com.avimax.central.dto.SensorResponseDto;
import com.avimax.central.service.SensorService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
public class SensorController {
    private final SensorService sensorService;

    public SensorController(SensorService sensorService) {
        this.sensorService = sensorService;
    }

    @GetMapping("/api/sensores")
    public ResponseEntity<List<SensorResponseDto>> listAll() {
        return ResponseEntity.ok(sensorService.findAll());
    }

    @PostMapping("/api/sensores")
    public ResponseEntity<SensorResponseDto> create(@Valid @RequestBody SensorRequestDto dto) {
        SensorResponseDto created = sensorService.create(dto);
        return ResponseEntity.created(URI.create("/api/sensores/" + created.getId())).body(created);
    }

    @GetMapping("/api/sensores/{id}")
    public ResponseEntity<SensorResponseDto> get(@PathVariable Long id) {
        return ResponseEntity.ok(sensorService.get(id));
    }

    @PutMapping("/api/sensores/{id}")
    public ResponseEntity<SensorResponseDto> update(@PathVariable Long id, @Valid @RequestBody SensorRequestDto dto) {
        return ResponseEntity.ok(sensorService.update(id, dto));
    }

    @GetMapping("/api/gateways/{gatewayId}/sensores")
    public ResponseEntity<List<SensorResponseDto>> byGateway(@PathVariable Long gatewayId) {
        return ResponseEntity.ok(sensorService.findByGateway(gatewayId));
    }

    @GetMapping("/api/galpones/{galponId}/sensores")
    public ResponseEntity<List<SensorResponseDto>> byGalpon(@PathVariable Long galponId) {
        return ResponseEntity.ok(sensorService.findByGalpon(galponId));
    }
}
