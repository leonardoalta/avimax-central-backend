package com.avimax.central.dto;

import java.time.OffsetDateTime;
import java.util.List;

public record MqttStatusDto(
        boolean connected,
        String brokerUrl,
        String clientId,
        List<String> subscriptions,
        OffsetDateTime lastMessageReceivedAt,
        long totalMessagesReceived,
        String lastError,
        OffsetDateTime lastErrorAt
) {
}
