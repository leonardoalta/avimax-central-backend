package com.avimax.central.dto;

import java.time.OffsetDateTime;

public record SensorReadingFilter(
        OffsetDateTime start,
        OffsetDateTime end,
        String variable,
        Long gatewayId,
        String gatewayCode,
        Long sensorId,
        String sensorCode
) {}
