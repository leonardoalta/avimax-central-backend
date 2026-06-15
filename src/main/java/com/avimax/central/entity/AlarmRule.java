package com.avimax.central.entity;

import com.avimax.central.enums.AlarmSeverity;
import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "alarm_rules")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AlarmRule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long galponId;
    private String name;
    private String variable;
    private String conditionType;
    private Double threshold;
    private String unit;
    private Integer minimumDurationSeconds;

    @Enumerated(EnumType.STRING)
    private AlarmSeverity severity;

    private String message;
    private Boolean active;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
