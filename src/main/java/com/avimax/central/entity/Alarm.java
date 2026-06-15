package com.avimax.central.entity;

import com.avimax.central.enums.AlarmSeverity;
import com.avimax.central.enums.AlarmStatus;
import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "alarms")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Alarm {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long galponId;
    private Long ruleId;
    private String variable;
    private Double detectedValue;
    private Double threshold;

    @Enumerated(EnumType.STRING)
    private AlarmSeverity severity;

    private String message;

    @Enumerated(EnumType.STRING)
    private AlarmStatus status;

    private OffsetDateTime activatedAt;
    private OffsetDateTime acknowledgedAt;
    private OffsetDateTime resolvedAt;
    private OffsetDateTime closedAt;
}
