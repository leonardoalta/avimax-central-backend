package com.avimax.central.controller;

import com.avimax.central.dto.MqttStatusDto;
import com.avimax.central.dto.StatusHealthDto;
import com.avimax.central.repository.GalponRepository;
import com.avimax.central.service.MqttIngestionService;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.OffsetDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/status")
public class StatusController {

    private final GalponRepository galponRepository;
    private final ObjectProvider<MqttIngestionService> mqttProvider;

    public StatusController(GalponRepository galponRepository,
                            ObjectProvider<MqttIngestionService> mqttProvider) {
        this.galponRepository = galponRepository;
        this.mqttProvider = mqttProvider;
    }

    @GetMapping("/health")
    public ResponseEntity<StatusHealthDto> health() {
        String dbStatus;
        try {
            galponRepository.count();
            dbStatus = "UP";
        } catch (Exception e) {
            dbStatus = "DOWN";
        }

        StatusHealthDto dto = new StatusHealthDto(
                "OK",
                "avimax-central-backend",
                OffsetDateTime.now(),
                dbStatus
        );
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/mqtt")
    public ResponseEntity<MqttStatusDto> mqtt() {
        MqttIngestionService mqtt = mqttProvider.getIfAvailable();

        if (mqtt == null) {
            MqttStatusDto dto = new MqttStatusDto(
                    false,
                    null,
                    null,
                    List.of(),
                    null,
                    0L,
                    "MQTT service not available",
                    null
            );
            return ResponseEntity.ok(dto);
        }

        MqttStatusDto dto = new MqttStatusDto(
                mqtt.isConnected(),
                mqtt.getBrokerUrl(),
                mqtt.getClientId(),
                mqtt.getSubscriptions(),
                mqtt.getLastMessageReceivedAt(),
                mqtt.getTotalMessagesReceived(),
                mqtt.getLastError(),
                mqtt.getLastErrorAt()
        );
        return ResponseEntity.ok(dto);
    }
}
