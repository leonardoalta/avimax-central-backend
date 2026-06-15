package com.avimax.central.entity;

import com.avimax.central.enums.OriginType;
import com.avimax.central.enums.SyncStatus;
import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "sync_events")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SyncEvent {
    @Id
    private UUID id;
    private Long galponId;
    private Long gatewayId;

    @Enumerated(EnumType.STRING)
    private OriginType source;

    private String eventType;
    private String entityType;
    private String entityId;
    private Integer version;

    @Column(columnDefinition = "jsonb", insertable = false, updatable = false)
    private String payload;

    @Enumerated(EnumType.STRING)
    private SyncStatus status;
    private OffsetDateTime createdAt;
    private OffsetDateTime syncedAt;
    private OffsetDateTime appliedAt;
}
