package com.avimax.central.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "actuator_programming_syncs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ActuatorProgrammingSync {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long galponId;
    private Long gatewayId;
    private String actuatorType;
    private Long actuatorId;
    private Double temperatureOn;
    private Double temperatureOff;
    private Integer workDurationSeconds;

    private String status;
    private String message;

    private OffsetDateTime createdAt;
    private OffsetDateTime sentAt;
    private OffsetDateTime appliedAt;

    @Column(name = "retry_count", nullable = false)
    private Integer retryCount = 0;

    private OffsetDateTime lastRetryAt;
    private String lastError;

    @PrePersist
    public void prePersist() {
        if (retryCount == null) {
            retryCount = 0;
        }
    }
}
