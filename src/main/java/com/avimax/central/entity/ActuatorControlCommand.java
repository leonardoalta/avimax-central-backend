package com.avimax.central.entity;

import com.avimax.central.enums.ActuatorType;
import com.avimax.central.enums.CommandStatus;
import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "actuator_control_commands")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ActuatorControlCommand {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long galponId;
    private Long gatewayId;

    @Enumerated(EnumType.STRING)
    private ActuatorType actuatorType;

    private Long actuatorId;
    private String action;
    private String reason;

    @Enumerated(EnumType.STRING)
    private CommandStatus status;

    private OffsetDateTime createdAt;
    private OffsetDateTime dispatchedAt;
    private OffsetDateTime executedAt;
    private String responseMessage;

    @Column(name = "work_duration_seconds")
    private Integer workDurationSeconds;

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
