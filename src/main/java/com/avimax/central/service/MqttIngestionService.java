package com.avimax.central.service;

import com.avimax.central.entity.Gateway;
import com.avimax.central.entity.Sensor;
import com.avimax.central.entity.SensorReading;
import com.avimax.central.enums.GatewayEstado;
import com.avimax.central.repository.GatewayRepository;
import com.avimax.central.repository.SensorRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class MqttIngestionService {

    private static final Logger log = LoggerFactory.getLogger(MqttIngestionService.class);

    private final SensorReadingService readingService;
    private final GatewayRepository gatewayRepository;
    private final SensorService sensorService;
    private final SensorRepository sensorRepository;
    private final FlockService flockService;
    private final AlarmEvaluationService alarmEvaluationService;
    private final ActuatorControlService actuatorControlService;
    private final SyncEventService syncEventService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${mqtt.broker-url}")
    private String brokerUrl;

    @Value("${mqtt.client-id}")
    private String clientId;

    private MqttClient client;

    // métricas expuestas en /api/status/mqtt
    private volatile boolean connected = false;
    private volatile OffsetDateTime lastMessageReceivedAt;
    private final AtomicLong totalMessagesReceived = new AtomicLong(0);
    private volatile String lastError;
    private volatile OffsetDateTime lastErrorAt;

    private static final List<String> SUBSCRIPTIONS = List.of(
            "avicola/galpon/+/lecturas",
            "avicola/galpon/+/actuadores/respuestas",
            "avicola/gateway/+/estado",
            "avicola/galpon/+/sync/ack"
    );

    public MqttIngestionService(SensorReadingService readingService,
                                GatewayRepository gatewayRepository,
                                SensorService sensorService,
                                SensorRepository sensorRepository,
                                FlockService flockService,
                                AlarmEvaluationService alarmEvaluationService,
                                ActuatorControlService actuatorControlService,
                                SyncEventService syncEventService) {
        this.readingService = readingService;
        this.gatewayRepository = gatewayRepository;
        this.sensorService = sensorService;
        this.sensorRepository = sensorRepository;
        this.flockService = flockService;
        this.alarmEvaluationService = alarmEvaluationService;
        this.actuatorControlService = actuatorControlService;
        this.syncEventService = syncEventService;
    }

    @PostConstruct
    public void init() {
        try {
            client = new MqttClient(brokerUrl, clientId + "-listener", new MemoryPersistence());

            MqttConnectOptions options = new MqttConnectOptions();
            options.setAutomaticReconnect(true);
            options.setCleanSession(true);
            options.setConnectionTimeout(10);
            options.setKeepAliveInterval(60);
            client.connect(options);
            connected = true;

            client.subscribe("avicola/galpon/+/lecturas", 1, this::handleMessage);
            client.subscribe("avicola/galpon/+/actuadores/respuestas", 1, this::handleMessage);
            client.subscribe("avicola/gateway/+/estado", 1, this::handleMessage);
            client.subscribe("avicola/galpon/+/sync/ack", 1, this::handleMessage);

            log.info("[MQTT] Listener iniciado en broker: {} — suscrito a {} topics", brokerUrl, SUBSCRIPTIONS.size());

        } catch (Exception e) {
            connected = false;
            lastError = e.getMessage();
            lastErrorAt = OffsetDateTime.now();
            log.error("[MQTT] Listener no pudo iniciar: {}", e.getMessage());
        }
    }

    private void handleMessage(String topic, MqttMessage message) {
        totalMessagesReceived.incrementAndGet();
        lastMessageReceivedAt = OffsetDateTime.now();
        try {
            String payload = new String(message.getPayload(), StandardCharsets.UTF_8);

            if (topic.endsWith("/lecturas")) {
                processReading(topic, payload);
            } else if (topic.endsWith("/actuadores/respuestas")) {
                processActuatorResponse(topic, payload);
            } else if (topic.contains("/gateway/") && topic.endsWith("/estado")) {
                processGatewayHeartbeat(topic, payload);
            } else if (topic.endsWith("/sync/ack")) {
                processSyncAck(payload);
            }

        } catch (Exception e) {
            lastError = e.getMessage();
            lastErrorAt = OffsetDateTime.now();
            log.error("[MQTT] Error procesando mensaje en topic {}: {}", topic, e.getMessage());
        }
    }

    public boolean isConnected() {
        return connected && client != null && client.isConnected();
    }

    public OffsetDateTime getLastMessageReceivedAt() { return lastMessageReceivedAt; }
    public long getTotalMessagesReceived()           { return totalMessagesReceived.get(); }
    public String getLastError()                     { return lastError; }
    public OffsetDateTime getLastErrorAt()           { return lastErrorAt; }
    public String getBrokerUrl()                     { return brokerUrl; }
    public String getClientId()                      { return clientId; }
    public List<String> getSubscriptions()           { return SUBSCRIPTIONS; }

    private void processReading(String topic, String payload) throws Exception {
        JsonNode root = objectMapper.readTree(payload);

        Long galponIdFromTopic = extractGalponId(topic);
        Long galponIdFromPayload = root.path("galpon_id").asLong();

        if (galponIdFromTopic == null || galponIdFromPayload == 0 || !galponIdFromTopic.equals(galponIdFromPayload)) {
            throw new IllegalArgumentException("galpon_id mismatch between topic and payload");
        }

        String gatewayCode = root.path("gateway_id").asText(null);

        if (gatewayCode == null || gatewayCode.isBlank()) {
            throw new IllegalArgumentException("gateway_id is required");
        }

        Gateway gateway = gatewayRepository.findByGatewayCode(gatewayCode)
                .orElseThrow(() -> new IllegalArgumentException("Gateway not found: " + gatewayCode));

        if (!gateway.getGalponId().equals(galponIdFromTopic)) {
            throw new IllegalArgumentException("Gateway does not belong to galpon");
        }

        gateway.setEstado(GatewayEstado.CONECTADO);
        gateway.setUltimaConexion(OffsetDateTime.now());
        gatewayRepository.save(gateway);

        if (!root.has("readings") || !root.get("readings").isArray()) {
            return;
        }

        for (JsonNode readingNode : root.get("readings")) {
            String sensorCode = readingNode.path("sensor").asText(null);

            Optional<Sensor> sensorOpt = resolveSensor(gateway.getId(), sensorCode);
            Long sensorId = sensorOpt.map(Sensor::getId).orElse(null);

            Double temperature = readingNode.hasNonNull("temperatura_c")
                    ? readingNode.get("temperatura_c").asDouble()
                    : null;

            Double humidity = readingNode.hasNonNull("humedad_relativa")
                    ? readingNode.get("humedad_relativa").asDouble()
                    : null;

            Double nh3 = readingNode.hasNonNull("nh3_ppm")
                    ? readingNode.get("nh3_ppm").asDouble()
                    : null;

            OffsetDateTime recordedAt = parseTimestamp(root.path("timestamp").asText(null));

            SensorReading sr = SensorReading.builder()
                    .galponId(galponIdFromTopic)
                    .flockId(flockService.getActiveByGalpon(galponIdFromTopic).map(f -> f.getId()).orElse(null))
                    .gatewayId(gateway.getId())
                    .sensorId(sensorId)
                    .recordedAt(recordedAt)
                    .sourceTopic(topic)
                    .temperatureC(temperature)
                    .humidityPercent(humidity)
                    .nh3Ppm(nh3)
                    .createdAt(OffsetDateTime.now())
                    .build();

            readingService.save(sr);

            if (sensorOpt.isPresent()) {
                sensorService.touchLastReadingByGatewayAndSensorCode(gateway.getId(), sensorOpt.get().getCodigo());
            } else {
                log.warn("[MQTT] Sensor no encontrado para gatewayId={}, sensorCode={}", gateway.getId(), sensorCode);
            }

            alarmEvaluationService.evaluate(galponIdFromTopic, temperature, humidity, nh3);
            actuatorControlService.onReading(galponIdFromTopic, gateway.getId(), temperature, humidity, nh3);
        }
    }

    private Optional<Sensor> resolveSensor(Long gatewayId, String sensorCode) {
        if (sensorCode == null || sensorCode.isBlank()) {
            return Optional.empty();
        }

        Optional<Sensor> byCodigo = sensorRepository.findByGatewayIdAndCodigo(gatewayId, sensorCode);

        if (byCodigo.isPresent()) {
            return byCodigo;
        }

        return sensorRepository.findByGatewayIdAndNombre(gatewayId, sensorCode);
    }

    private void processActuatorResponse(String topic, String payload) throws Exception {
        JsonNode root = objectMapper.readTree(payload);

        // Acepta camelCase (spec) y snake_case (compatibilidad)
        Long commandId = readLong(root, "commandId", "command_id");
        Long galponId  = readLong(root, "galponId",  "galpon_id");
        String status  = root.path("status").asText(null);
        String message = root.path("message").asText(null);
        String executedAtRaw = root.has("executedAt")
                ? root.path("executedAt").asText(null)
                : root.path("executed_at").asText(null);
        OffsetDateTime executedAt = parseTimestamp(executedAtRaw);

        if (commandId == null || commandId == 0) {
            log.warn("[MQTT] Respuesta de actuador sin commandId válido en topic {}: {}", topic, payload);
            return;
        }

        log.info("[MQTT] Respuesta de actuador recibida — commandId={}, galponId={}, status={}", commandId, galponId, status);

        actuatorControlService.onActuatorResponse(commandId, galponId, status, message, executedAt);
    }

    /** Lee un Long buscando primero clave camelCase, luego snake_case. */
    private Long readLong(JsonNode node, String camelKey, String snakeKey) {
        JsonNode n = node.has(camelKey) ? node.get(camelKey) : node.get(snakeKey);
        if (n == null || n.isNull()) return null;
        return n.asLong();
    }

    private void processGatewayHeartbeat(String topic, String payload) throws Exception {
        JsonNode root = objectMapper.readTree(payload);

        String gatewayCode = root.path("gateway_id").asText(null);

        if (gatewayCode == null || gatewayCode.isBlank()) {
            return;
        }

        gatewayRepository.findByGatewayCode(gatewayCode).ifPresent(gateway -> {
            gateway.setEstado(GatewayEstado.CONECTADO);
            gateway.setUltimaConexion(OffsetDateTime.now());
            gatewayRepository.save(gateway);
        });
    }

    private void processSyncAck(String payload) throws Exception {
        JsonNode root = objectMapper.readTree(payload);

        if (root.hasNonNull("event_id")) {
            try {
                syncEventService.ack(java.util.UUID.fromString(root.get("event_id").asText()));
            } catch (Exception ignored) {
            }
        }
    }

    private Long extractGalponId(String topic) {
        String[] parts = topic.split("/");

        if (parts.length < 4) {
            return null;
        }

        try {
            return Long.parseLong(parts[2]);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private OffsetDateTime parseTimestamp(String timestamp) {
        if (timestamp == null || timestamp.isBlank()) {
            return OffsetDateTime.now();
        }

        try {
            return OffsetDateTime.parse(timestamp);
        } catch (DateTimeParseException ex) {
            return OffsetDateTime.now();
        }
    }
}