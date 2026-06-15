package com.avimax.central.dto;

import java.util.List;

public record ProvisioningGalponRequest(
        String code,
        String name,
        String location,
        String gatewayCode,
        String gatewayName,
        String mqttBrokerUrl,
        List<ProvisioningSensorRequest> sensors,
        ProvisioningActuatorRequest actuators,
        boolean createDefaultRules
) {}
