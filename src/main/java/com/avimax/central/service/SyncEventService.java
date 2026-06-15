package com.avimax.central.service;

import com.avimax.central.entity.SyncEvent;
import com.avimax.central.enums.SyncStatus;
import com.avimax.central.repository.SyncEventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class SyncEventService {
    private final SyncEventRepository repository;

    public SyncEventService(SyncEventRepository repository) {
        this.repository = repository;
    }

    public SyncEvent create(SyncEvent event) {
        if (event.getId() == null) event.setId(UUID.randomUUID());
        event.setCreatedAt(OffsetDateTime.now());
        if (event.getStatus() == null) event.setStatus(SyncStatus.PENDING);
        return repository.save(event);
    }

    public List<SyncEvent> pendingByGalpon(Long galponId) {
        return repository.findByGalponIdAndStatus(galponId, SyncStatus.PENDING);
    }

    public SyncEvent ack(UUID eventId) {
        SyncEvent e = repository.findById(eventId).orElseThrow(() -> new IllegalArgumentException("Sync event not found"));
        e.setStatus(SyncStatus.SYNCED);
        e.setSyncedAt(OffsetDateTime.now());
        e.setAppliedAt(OffsetDateTime.now());
        return repository.save(e);
    }
}
