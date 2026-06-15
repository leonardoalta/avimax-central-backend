package com.avimax.central.controller;

import com.avimax.central.dto.GatewayRequestDto;
import com.avimax.central.dto.GatewayResponseDto;
import com.avimax.central.service.GatewayService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
public class GatewayController {
    private final GatewayService gatewayService;

    public GatewayController(GatewayService gatewayService) {
        this.gatewayService = gatewayService;
    }

    @GetMapping("/api/gateways")
    public ResponseEntity<List<GatewayResponseDto>> listAll() {
        return ResponseEntity.ok(gatewayService.findAll());
    }

    @PostMapping("/api/gateways")
    public ResponseEntity<GatewayResponseDto> create(@Valid @RequestBody GatewayRequestDto dto) {
        GatewayResponseDto created = gatewayService.create(dto);
        return ResponseEntity.created(URI.create("/api/gateways/" + created.getId())).body(created);
    }

    @GetMapping("/api/gateways/{id}")
    public ResponseEntity<GatewayResponseDto> get(@PathVariable Long id) {
        return ResponseEntity.ok(gatewayService.get(id));
    }

    @PutMapping("/api/gateways/{id}")
    public ResponseEntity<GatewayResponseDto> update(@PathVariable Long id, @Valid @RequestBody GatewayRequestDto dto) {
        return ResponseEntity.ok(gatewayService.update(id, dto));
    }

    @GetMapping("/api/galpones/{galponId}/gateways")
    public ResponseEntity<List<GatewayResponseDto>> byGalpon(@PathVariable Long galponId) {
        return ResponseEntity.ok(gatewayService.findByGalpon(galponId));
    }
}
