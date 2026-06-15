package com.avimax.central.dto;

import java.time.OffsetDateTime;

public record ActuatorProgrammingResponse(
        Long configId,
        Long galponId,
        Long gatewayId,
        String actuatorType,
        Long actuatorId,
        Double temperatureOn,
        Double temperatureOff,
        Integer workDurationSeconds,
        String syncStatus,
        String message,
        OffsetDateTime createdAt,
        OffsetDateTime sentAt,
        OffsetDateTime appliedAt
) {}
