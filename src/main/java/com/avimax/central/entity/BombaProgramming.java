package com.avimax.central.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "bomba_programming")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BombaProgramming {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long actuatorId;
    private Long galponId;

    @Column(columnDefinition = "text")
    private String triggerCondition;

    @Column(columnDefinition = "text")
    private String action;

    private Boolean active;
    private Integer version;
    private String origin;
    private OffsetDateTime updatedAt;

    @Column(name = "work_duration_seconds")
    private Integer workDurationSeconds;
}
