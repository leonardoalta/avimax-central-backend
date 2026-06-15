package com.avimax.central.service;

import com.avimax.central.entity.ActuatorProgrammingSync;
import com.avimax.central.repository.ActuatorProgrammingSyncRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;

@Service
public class MqttProgrammingAckListenerService {

    private static final Logger log = LoggerFactory.getLogger(MqttProgrammingAckListenerService.class);
    private static final int QOS = 1;
    private static final String STATUS_APPLIED = "APPLIED";
    private static final String STATUS_ERROR = "ERROR";

    private final ActuatorProgrammingSyncRepository syncRepository;
    private final ObjectMapper objectMapper;

    @Value("${mqtt.broker-url}")
    private String brokerUrl;

    @Value("${mqtt.client-id}")
    private String clientId;

    private MqttClient client;

    public MqttProgrammingAckListenerService(ActuatorProgrammingSyncRepository syncRepository,
                                              ObjectMapper objectMapper) {
        this.syncRepository = syncRepository;
        this.objectMapper = objectMapper;
    }

    @PostConstruct
    public void start() {
        try {
            client = new MqttClient(brokerUrl, clientId + "-prog-ack-listener", new MemoryPersistence());
            MqttConnectOptions options = new MqttConnectOptions();
            options.setAutomaticReconnect(true);
            options.setCleanSession(true);
            options.setConnectionTimeout(10);
            options.setKeepAliveInterval(60);
            client.connect(options);
            client.subscribe("avicola/galpon/+/config/programming/ack", QOS, this::handleAck);
            log.info("[ProgAckListener] Suscrito a avicola/galpon/+/config/programming/ack en {}", brokerUrl);
        } catch (Exception e) {
            log.error("[ProgAckListener] No se pudo iniciar: {}", e.getMessage());
        }
    }

    @PreDestroy
    public void stop() {
        try {
            if (client != null && client.isConnected()) client.disconnect();
            if (client != null) client.close();
        } catch (Exception e) {
            log.warn("[ProgAckListener] Error al cerrar: {}", e.getMessage());
        }
    }

    private void handleAck(String topic, MqttMessage message) {
        String raw = new String(message.getPayload(), StandardCharsets.UTF_8);
        try {
            JsonNode root = objectMapper.readTree(raw);
            processAck(root);
        } catch (Exception e) {
            log.error("[ProgAckListener] JSON inválido en topic {}: {}", topic, e.getMessage());
        }
    }

    private void processAck(JsonNode root) {
        Long configId = root.hasNonNull("configId") ? root.get("configId").asLong() : null;
        String status  = root.path("status").asText(null);
        String message = root.path("message").asText(null);

        if (configId == null) {
            log.warn("[ProgAckListener] ACK sin configId — ignorando");
            return;
        }

        ActuatorProgrammingSync sync = syncRepository.findById(configId).orElse(null);
        if (sync == null) {
            log.warn("[ProgAckListener] configId={} no encontrado — ignorando ACK", configId);
            return;
        }

        String currentStatus = sync.getStatus();
        if (STATUS_APPLIED.equalsIgnoreCase(currentStatus) && STATUS_APPLIED.equalsIgnoreCase(status)) {
            log.info("[ProgAckListener] ACK duplicado configId={} (ya APPLIED) — ignorado", configId);
            return;
        }
        if (STATUS_ERROR.equalsIgnoreCase(currentStatus) && STATUS_ERROR.equalsIgnoreCase(status)) {
            log.info("[ProgAckListener] ACK duplicado configId={} (ya ERROR) — ignorado", configId);
            return;
        }

        if (STATUS_APPLIED.equalsIgnoreCase(status)) {
            sync.setStatus(STATUS_APPLIED);
            sync.setMessage(message);
            sync.setAppliedAt(OffsetDateTime.now());
            syncRepository.save(sync);
            log.info("[ProgAckListener] configId={} marcado APPLIED (actuatorType={}, actuatorId={})",
                    configId, sync.getActuatorType(), sync.getActuatorId());
        } else if (STATUS_ERROR.equalsIgnoreCase(status)) {
            sync.setStatus(STATUS_ERROR);
            sync.setMessage(message);
            sync.setAppliedAt(OffsetDateTime.now());
            syncRepository.save(sync);
            log.warn("[ProgAckListener] configId={} marcado ERROR: {}", configId, message);
        } else {
            log.warn("[ProgAckListener] configId={} — status desconocido '{}' — ignorando", configId, status);
        }
    }
}
