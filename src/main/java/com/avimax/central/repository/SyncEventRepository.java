package com.avimax.central.repository;

import com.avimax.central.entity.SyncEvent;
import com.avimax.central.enums.SyncStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SyncEventRepository extends JpaRepository<SyncEvent, UUID> {
    List<SyncEvent> findByGalponIdAndStatus(Long galponId, SyncStatus status);
}
