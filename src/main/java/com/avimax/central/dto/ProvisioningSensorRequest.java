package com.avimax.central.dto;

public record ProvisioningSensorRequest(
        String code,
        String name,
        String type,
        String unit
) {}
