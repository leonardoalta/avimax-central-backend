package com.avimax.central.dto;

import java.util.Map;

public record ProvisioningGalponResponse(
        Long galponId,
        String galponCode,
        String galponName,
        Long gatewayId,
        String gatewayCode,
        String mqttBrokerUrl,
        Map<String, String> localEnvironment,
        String localRunCommand,
        Map<String, String> mqttTopics,
        CreatedResources createdResources
) {
    public record CreatedResources(
            int sensors,
            int extractors,
            int criadoras,
            int bombas,
            int defaultRules
    ) {}
}
