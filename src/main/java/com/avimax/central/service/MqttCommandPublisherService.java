package com.avimax.central.service;

import com.avimax.central.entity.ActuatorControlCommand;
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
public class MqttCommandPublisherService {

    private static final Logger log = LoggerFactory.getLogger(MqttCommandPublisherService.class);

    private static final int QOS = 1;
    private static final boolean RETAINED = false;

    private final ObjectMapper objectMapper;

    @Value("${mqtt.broker-url}")
    private String brokerUrl;

    @Value("${mqtt.client-id}")
    private String clientId;

    private MqttClient client;

    public MqttCommandPublisherService() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.disable(com.fasterxml.jackson.databind.SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    @PostConstruct
    public void init() {
        try {
            client = new MqttClient(brokerUrl, clientId + "-cmd-publisher", new MemoryPersistence());
            MqttConnectOptions options = new MqttConnectOptions();
            options.setAutomaticReconnect(true);
            options.setCleanSession(true);
            options.setConnectionTimeout(10);
            options.setKeepAliveInterval(60);
            client.connect(options);
            log.info("MqttCommandPublisherService conectado a {}", brokerUrl);
        } catch (Exception e) {
            log.error("No se pudo conectar el publisher MQTT de comandos: {}", e.getMessage());
            // No lanzamos excepción aquí para no impedir el arranque.
            // publishCommand() fallará si el cliente no está conectado.
        }
    }

    @PreDestroy
    public void shutdown() {
        try {
            if (client != null && client.isConnected()) {
                client.disconnect();
            }
            if (client != null) {
                client.close();
            }
        } catch (Exception e) {
            log.warn("Error al cerrar MqttCommandPublisherService: {}", e.getMessage());
        }
    }

    /**
     * Publica un comando de actuador al topic:
     *   avicola/galpon/{galponId}/actuadores/cmd
     *
     * QoS 1, retained = false.
     *
     * @throws RuntimeException si la publicación falla (el llamador debe manejar el error)
     */
    public void publishCommand(ActuatorControlCommand command) {
        try {
            ensureConnected();

            String topic = "avicola/galpon/" + command.getGalponId() + "/actuadores/cmd";

            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("commandId", command.getId());
            payload.put("galponId", command.getGalponId());
            payload.put("gatewayId", command.getGatewayId());
            payload.put("actuatorType", command.getActuatorType() != null ? command.getActuatorType().name() : null);
            payload.put("actuatorId", command.getActuatorId());
            payload.put("action", command.getAction());
            payload.put("reason", command.getReason());
            payload.put("workDurationSeconds", command.getWorkDurationSeconds());
            payload.put("createdAt", command.getCreatedAt());

            byte[] body = objectMapper.writeValueAsBytes(payload);

            MqttMessage message = new MqttMessage(body);
            message.setQos(QOS);
            message.setRetained(RETAINED);

            client.publish(topic, message);

            log.info("Comando {} publicado en {} [action={}, actuatorType={}]",
                    command.getId(), topic, command.getAction(),
                    command.getActuatorType() != null ? command.getActuatorType().name() : "null");

        } catch (Exception e) {
            log.error("Error publicando comando {} por MQTT: {}", command.getId(), e.getMessage());
            throw new RuntimeException("Error al publicar el comando " + command.getId() + " por MQTT", e);
        }
    }

    public void publishAlarm(Object payload, Long galponId) {
        try {
            ensureConnected();
            String topic = "avicola/galpon/" + galponId + "/alarmas";
            byte[] body = objectMapper.writeValueAsBytes(payload);
            MqttMessage message = new MqttMessage(body);
            message.setQos(QOS);
            message.setRetained(false);
            client.publish(topic, message);
            log.info("Alarma publicada en {}", topic);
        } catch (Exception e) {
            log.error("Error publicando alarma en galpon {}: {}", galponId, e.getMessage());
            throw new RuntimeException("Failed to publish alarm", e);
        }
    }

    private void ensureConnected() throws Exception {
        if (client == null) {
            throw new IllegalStateException("Cliente MQTT no inicializado");
        }
        if (!client.isConnected()) {
            log.warn("Cliente MQTT desconectado, intentando reconectar...");
            MqttConnectOptions options = new MqttConnectOptions();
            options.setAutomaticReconnect(true);
            options.setCleanSession(true);
            options.setConnectionTimeout(10);
            options.setKeepAliveInterval(60);
            client.connect(options);
        }
    }
}
