package com.avimax.central.service;

import com.avimax.central.entity.ActuatorProgrammingSync;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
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
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class MqttProgrammingPublisherService {

    private static final Logger log = LoggerFactory.getLogger(MqttProgrammingPublisherService.class);
    private static final int QOS = 1;
    private static final boolean RETAINED = false;

    private final ObjectMapper objectMapper;

    @Value("${mqtt.broker-url}")
    private String brokerUrl;

    @Value("${mqtt.client-id}")
    private String clientId;

    private MqttClient client;

    public MqttProgrammingPublisherService() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.disable(com.fasterxml.jackson.databind.SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    @PostConstruct
    public void init() {
        try {
            client = new MqttClient(brokerUrl, clientId + "-prog-publisher", new MemoryPersistence());
            MqttConnectOptions options = new MqttConnectOptions();
            options.setAutomaticReconnect(true);
            options.setCleanSession(true);
            options.setConnectionTimeout(10);
            options.setKeepAliveInterval(60);
            client.connect(options);
            log.info("[ProgPublisher] Conectado a {}", brokerUrl);
        } catch (Exception e) {
            log.error("[ProgPublisher] No se pudo conectar: {}", e.getMessage());
        }
    }

    @PreDestroy
    public void shutdown() {
        try {
            if (client != null && client.isConnected()) client.disconnect();
            if (client != null) client.close();
        } catch (Exception e) {
            log.warn("[ProgPublisher] Error al cerrar: {}", e.getMessage());
        }
    }

    public void publishProgramming(ActuatorProgrammingSync sync) {
        try {
            ensureConnected();
            String topic = "avicola/galpon/" + sync.getGalponId() + "/config/programming";

            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("configId", sync.getId());
            payload.put("galponId", sync.getGalponId());
            payload.put("gatewayId", sync.getGatewayId());
            payload.put("actuatorType", sync.getActuatorType());
            payload.put("actuatorId", sync.getActuatorId());
            payload.put("temperatureOn", sync.getTemperatureOn());
            payload.put("temperatureOff", sync.getTemperatureOff());
            payload.put("workDurationSeconds", sync.getWorkDurationSeconds());
            payload.put("reason", "PROGRAMMING_UPDATE");
            payload.put("createdAt", sync.getCreatedAt() != null ? sync.getCreatedAt().toString() : null);

            MqttMessage message = new MqttMessage(objectMapper.writeValueAsBytes(payload));
            message.setQos(QOS);
            message.setRetained(RETAINED);
            client.publish(topic, message);

            log.info("[ProgPublisher] Programación {} publicada en {} [type={}, actuator={}]",
                    sync.getId(), topic, sync.getActuatorType(), sync.getActuatorId());
        } catch (Exception e) {
            log.error("[ProgPublisher] Error publicando config {}: {}", sync.getId(), e.getMessage());
            throw new RuntimeException("Error al publicar programación " + sync.getId() + " por MQTT", e);
        }
    }

    private void ensureConnected() throws Exception {
        if (client == null) throw new IllegalStateException("Cliente MQTT no inicializado");
        if (!client.isConnected()) {
            MqttConnectOptions options = new MqttConnectOptions();
            options.setAutomaticReconnect(true);
            options.setCleanSession(true);
            options.setConnectionTimeout(10);
            options.setKeepAliveInterval(60);
            client.connect(options);
        }
    }

    public boolean isConnected() {
        return client != null && client.isConnected();
    }

    public String getClientStatus() {
        return client == null ? "NOT_INITIALIZED" : (client.isConnected() ? "CONNECTED" : "DISCONNECTED");
    }
}
