package com.avimax.central.controller;

import com.avimax.central.entity.Flock;
import com.avimax.central.service.FlockService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/galpones/{galponId}/flocks")
public class FlockController {
    private final FlockService service;

    public FlockController(FlockService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<Flock>> list(@PathVariable Long galponId) {
        return ResponseEntity.ok(service.listByGalpon(galponId));
    }

    @PostMapping
    public ResponseEntity<Flock> create(@PathVariable Long galponId, @RequestBody Flock f) {
        Flock created = service.create(galponId, f);
        return ResponseEntity.created(URI.create("/api/galpones/" + galponId + "/flocks/" + created.getId())).body(created);
    }

    @GetMapping("/active")
    public ResponseEntity<Flock> getActive(@PathVariable Long galponId) {
        Optional<Flock> f = service.getActiveByGalpon(galponId);
        return f.map(ResponseEntity::ok).orElse(ResponseEntity.noContent().build());
    }

    @PostMapping("/{flockId}/close")
    public ResponseEntity<Flock> close(@PathVariable Long galponId, @PathVariable Long flockId) {
        Flock updated = service.close(galponId, flockId);
        return ResponseEntity.ok(updated);
    }
}
