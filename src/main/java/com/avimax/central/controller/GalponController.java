package com.avimax.central.controller;

import com.avimax.central.entity.Galpon;
import com.avimax.central.service.GalponService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/galpones")
public class GalponController {
    private final GalponService service;

    public GalponController(GalponService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<Galpon>> list() {
        return ResponseEntity.ok(service.findAll());
    }

    @PostMapping
    public ResponseEntity<Galpon> create(@Validated @RequestBody Galpon g) {
        Galpon created = service.create(g);
        return ResponseEntity.created(URI.create("/api/galpones/" + created.getId())).body(created);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Galpon> get(@PathVariable Long id) {
        return service.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
}
