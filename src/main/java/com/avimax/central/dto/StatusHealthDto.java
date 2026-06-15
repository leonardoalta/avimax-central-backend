package com.avimax.central.dto;

import java.time.OffsetDateTime;

public record StatusHealthDto(
        String status,
        String service,
        OffsetDateTime timestamp,
        String database
) {
}
