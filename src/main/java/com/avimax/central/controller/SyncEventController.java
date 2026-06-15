package com.avimax.central.controller;

import com.avimax.central.entity.SyncEvent;
import com.avimax.central.service.SyncEventService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/sync")
public class SyncEventController {
    private final SyncEventService service;

    public SyncEventController(SyncEventService service) {
        this.service = service;
    }

    @PostMapping("/events")
    public ResponseEntity<SyncEvent> create(@RequestBody SyncEvent event) {
        return ResponseEntity.ok(service.create(event));
    }

    @GetMapping("/galpones/{galponId}/sync/events/pending")
    public ResponseEntity<List<SyncEvent>> pending(@PathVariable Long galponId) {
        return ResponseEntity.ok(service.pendingByGalpon(galponId));
    }

    @PostMapping("/events/{eventId}/ack")
    public ResponseEntity<SyncEvent> ack(@PathVariable UUID eventId) {
        return ResponseEntity.ok(service.ack(eventId));
    }
}
