package com.avimax.central.dto;

public record ProvisioningSummaryResponse(
        Long galponId,
        String galponCode,
        String galponName,
        String gatewayCode
) {}
