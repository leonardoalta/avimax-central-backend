package com.avimax.central.controller;

import com.avimax.central.dto.BombaProgrammingDto;
import com.avimax.central.dto.CriadoraProgrammingDto;
import com.avimax.central.entity.Bomba;
import com.avimax.central.entity.BombaProgramming;
import com.avimax.central.entity.BombaProgrammingHistory;
import com.avimax.central.entity.Criadora;
import com.avimax.central.entity.CriadoraProgramming;
import com.avimax.central.entity.CriadoraProgrammingHistory;
import com.avimax.central.service.BombaService;
import com.avimax.central.service.CriadoraService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/galpones/{galponId}")
public class CriadoraBombaController {
    private final CriadoraService criadoraService;
    private final BombaService bombaService;

    public CriadoraBombaController(CriadoraService criadoraService, BombaService bombaService) {
        this.criadoraService = criadoraService;
        this.bombaService = bombaService;
    }

    @PostMapping("/criadoras")
    public ResponseEntity<Criadora> createCriadora(@PathVariable Long galponId, @RequestBody Criadora c) {
        Criadora created = criadoraService.create(galponId, c);
        return ResponseEntity.created(URI.create("/api/galpones/"+galponId+"/criadoras/"+created.getId())).body(created);
    }

    @GetMapping("/criadoras")
    public ResponseEntity<List<Criadora>> listCriadoras(@PathVariable Long galponId) {
        return ResponseEntity.ok(criadoraService.list(galponId));
    }

    @PutMapping("/criadoras/{criadoraId}/programming")
    public ResponseEntity<List<CriadoraProgramming>> updateCriadoraProgramming(@PathVariable Long galponId, @PathVariable Long criadoraId, @RequestBody CriadoraProgrammingDto dto) {
        return ResponseEntity.ok(criadoraService.updateProgramming(galponId, criadoraId, dto));
    }

    @GetMapping("/criadoras/{criadoraId}/history")
    public ResponseEntity<List<CriadoraProgrammingHistory>> criadoraHistory(@PathVariable Long galponId, @PathVariable Long criadoraId) {
        return ResponseEntity.ok(criadoraService.history(criadoraId));
    }

    @PostMapping("/bombas")
    public ResponseEntity<Bomba> createBomba(@PathVariable Long galponId, @RequestBody Bomba b) {
        Bomba created = bombaService.create(galponId, b);
        return ResponseEntity.created(URI.create("/api/galpones/"+galponId+"/bombas/"+created.getId())).body(created);
    }

    @GetMapping("/bombas")
    public ResponseEntity<List<Bomba>> listBombas(@PathVariable Long galponId) {
        return ResponseEntity.ok(bombaService.list(galponId));
    }

    @PutMapping("/bombas/{bombaId}/programming")
    public ResponseEntity<List<BombaProgramming>> updateBombaProgramming(@PathVariable Long galponId, @PathVariable Long bombaId, @RequestBody BombaProgrammingDto dto) {
        return ResponseEntity.ok(bombaService.updateProgramming(galponId, bombaId, dto));
    }

    @GetMapping("/bombas/{bombaId}/history")
    public ResponseEntity<List<BombaProgrammingHistory>> bombaHistory(@PathVariable Long galponId, @PathVariable Long bombaId) {
        return ResponseEntity.ok(bombaService.history(bombaId));
    }
}
