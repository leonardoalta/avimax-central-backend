package com.avimax.central.dto;

public record ProvisioningActuatorRequest(
        int extractors,
        int criadoras,
        int bombas
) {}
