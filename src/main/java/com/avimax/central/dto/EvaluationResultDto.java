package com.avimax.central.dto;

import java.time.OffsetDateTime;
import java.util.List;

public record EvaluationResultDto(
        OffsetDateTime evaluatedAt,
        Long galponId,
        Long gatewayId,
        Double temperatureC,
        Double humidityPercent,
        Double nh3Ppm,
        CountsDto counts,
        List<SignalDto> signals
) {
    public record CountsDto(
            int extractorsTotal,
            int extractorsOn,
            int criadorasTotal,
            int criadorasOn,
            int bombasTotal,
            int bombasOn
    ) {}

    public record SignalDto(
            Long commandId,
            String actuatorType,
            Long actuatorId,
            String actuatorName,
            String command,
            Integer workDurationSeconds,
            String reason,
            OffsetDateTime createdAt
    ) {}
}
