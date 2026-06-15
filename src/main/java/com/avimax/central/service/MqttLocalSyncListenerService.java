package com.avimax.central.service;

import com.avimax.central.entity.*;
import com.avimax.central.enums.OriginType;
import com.avimax.central.enums.SyncStatus;
import com.avimax.central.repository.*;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Service
public class MqttLocalSyncListenerService {

    private static final Logger log = LoggerFactory.getLogger(MqttLocalSyncListenerService.class);
    private static final int QOS = 1;
    private static final String FIELD_FLOCK_ID    = "flockId";
    private static final String FIELD_RECORD_DATE = "recordDate";
    private static final String ORIGIN_LOCAL      = "LOCAL";
    private static final String SYNC_STATUS_SYNCED = "SYNCED";

    private final SyncEventRepository syncEventRepository;
    private final MortalityRecordRepository mortalityRecordRepository;
    private final WeightRecordRepository weightRecordRepository;
    private final ConsumptionRecordRepository consumptionRecordRepository;
    private final ExtractorRepository extractorRepository;
    private final CriadoraRepository criadoraRepository;
    private final BombaRepository bombaRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private FlockService flockService;

    @Value("${mqtt.broker-url}")
    private String brokerUrl;

    @Value("${mqtt.client-id}")
    private String clientId;

    private MqttClient client;

    public MqttLocalSyncListenerService(SyncEventRepository syncEventRepository,
                                         MortalityRecordRepository mortalityRecordRepository,
                                         WeightRecordRepository weightRecordRepository,
                                         ConsumptionRecordRepository consumptionRecordRepository,
                                         ExtractorRepository extractorRepository,
                                         CriadoraRepository criadoraRepository,
                                         BombaRepository bombaRepository) {
        this.syncEventRepository = syncEventRepository;
        this.mortalityRecordRepository = mortalityRecordRepository;
        this.weightRecordRepository = weightRecordRepository;
        this.consumptionRecordRepository = consumptionRecordRepository;
        this.extractorRepository = extractorRepository;
        this.criadoraRepository = criadoraRepository;
        this.bombaRepository = bombaRepository;
    }

    @PostConstruct
    public void start() {
        try {
            client = new MqttClient(brokerUrl, clientId + "-sync-listener", new MemoryPersistence());
            MqttConnectOptions options = new MqttConnectOptions();
            options.setAutomaticReconnect(true);
            options.setCleanSession(true);
            options.setConnectionTimeout(10);
            options.setKeepAliveInterval(60);
            client.connect(options);
            client.subscribe("avicola/galpon/+/sync/#", QOS, this::handleMessage);
            log.info("[SyncListener] Suscrito a avicola/galpon/+/sync/# en {}", brokerUrl);
        } catch (Exception e) {
            log.error("[SyncListener] No se pudo iniciar: {}", e.getMessage());
        }
    }

    @PreDestroy
    public void stop() {
        try {
            if (client != null && client.isConnected()) client.disconnect();
            if (client != null) client.close();
        } catch (Exception e) {
            log.warn("[SyncListener] Error al cerrar: {}", e.getMessage());
        }
    }

    private void handleMessage(String topic, MqttMessage message) {
        String payload = new String(message.getPayload(), StandardCharsets.UTF_8);
        try {
            JsonNode root = objectMapper.readTree(payload);
            processEvent(topic, root);
        } catch (Exception e) {
            log.error("[SyncListener] JSON inválido en topic {}: {}", topic, e.getMessage());
        }
    }

    public void processEvent(String topic, JsonNode root) {
        String eventIdStr = root.path("eventId").asText(null);
        String eventType  = root.path("eventType").asText(null);
        Long galponId     = root.hasNonNull("galponId") ? root.get("galponId").asLong() : null;

        if (galponId == null) {
            log.warn("[SyncListener] Evento sin galponId en topic {}", topic);
            return;
        }

        UUID eventId = parseUUID(eventIdStr);
        if (eventId != null && syncEventRepository.existsById(eventId)) {
            log.info("[SyncListener] Evento duplicado eventId={} — ignorado", eventId);
            return;
        }

        log.info("[SyncListener] Evento recibido: {} galponId={}", eventType, galponId);

        try {
            if ("MORTALITY_RECORDED".equals(eventType)) {
                processMortality(root, galponId);
            } else if ("WEIGHT_RECORDED".equals(eventType)) {
                processWeight(root, galponId);
            } else if ("CONSUMPTION_RECORDED".equals(eventType)) {
                processConsumption(root, galponId);
            } else if ("ACTUATOR_STATE_CHANGED".equals(eventType)) {
                processActuatorState(root, galponId);
            } else {
                log.warn("[SyncListener] Tipo de evento desconocido: {}", eventType);
                return;
            }
        } catch (Exception e) {
            log.error("[SyncListener] Error procesando evento {} en galpon {}: {}", eventType, galponId, e.getMessage());
            return;
        }

        if (eventId != null) {
            SyncEvent event = SyncEvent.builder()
                    .id(eventId)
                    .galponId(galponId)
                    .source(OriginType.RASPBERRY)
                    .eventType(eventType)
                    .entityType(entityTypeFor(eventType))
                    .entityId(root.path("localEntityId").asText(null))
                    .payload(null)
                    .status(SyncStatus.APPLIED)
                    .createdAt(OffsetDateTime.now())
                    .appliedAt(OffsetDateTime.now())
                    .build();
            syncEventRepository.save(event);
        }
    }

    private void processMortality(JsonNode root, Long galponId) {
        var activeFlock = flockService.getActiveByGalpon(galponId);
        if (activeFlock.isEmpty()) {
            log.warn("[SyncListener] No hay parvada activa en central para galponId={} — mortalidad omitida", galponId);
            return;
        }
        Long centralFlockId = activeFlock.get().getId();
        Long localFlockId   = root.hasNonNull(FIELD_FLOCK_ID) ? root.get(FIELD_FLOCK_ID).asLong() : null;

        LocalDate date      = parseDate(root.path(FIELD_RECORD_DATE).asText(null));
        Integer ageDays     = root.hasNonNull("ageDays")     ? root.get("ageDays").asInt()     : null;
        Integer maleCount   = root.hasNonNull("maleCount")   ? root.get("maleCount").asInt()   : 0;
        Integer femaleCount = root.hasNonNull("femaleCount") ? root.get("femaleCount").asInt() : 0;
        Integer totalCount  = root.hasNonNull("totalCount")  ? root.get("totalCount").asInt()  : (maleCount + femaleCount);
        String observations = root.path("observations").asText(null);

        if (date != null && mortalityRecordRepository.existsByFlockIdAndRecordDate(centralFlockId, date)) {
            log.info("[SyncListener] Mortalidad ya existe para parvada central {} en {} — omitiendo", centralFlockId, date);
            return;
        }

        MortalityRecord r = MortalityRecord.builder()
                .galponId(galponId)
                .flockId(centralFlockId)
                .recordDate(date != null ? date : LocalDate.now())
                .ageDays(ageDays != null ? ageDays : 0)
                .maleCount(maleCount)
                .femaleCount(femaleCount)
                .totalCount(totalCount)
                .observations(observations)
                .origin(ORIGIN_LOCAL)
                .syncStatus(SYNC_STATUS_SYNCED)
                .createdAt(OffsetDateTime.now())
                .build();
        mortalityRecordRepository.save(r);
        log.info("[SyncListener] Mortalidad guardada — galponId={}, centralFlockId={}, localFlockId={}, total={}",
                galponId, centralFlockId, localFlockId, totalCount);
    }

    private void processWeight(JsonNode root, Long galponId) {
        var activeFlock = flockService.getActiveByGalpon(galponId);
        if (activeFlock.isEmpty()) {
            log.warn("[SyncListener] No hay parvada activa en central para galponId={} — peso omitido", galponId);
            return;
        }
        Long centralFlockId  = activeFlock.get().getId();
        Long localFlockId    = root.hasNonNull(FIELD_FLOCK_ID) ? root.get(FIELD_FLOCK_ID).asLong() : null;
        Integer sampledBirds = root.hasNonNull("sampledBirdsCount") ? root.get("sampledBirdsCount").asInt() : null;
        Double avgWeight     = root.hasNonNull("averageWeight") ? root.get("averageWeight").asDouble() : null;
        Integer age          = root.hasNonNull("age") ? root.get("age").asInt() : 0;
        LocalDate date       = parseDate(root.path(FIELD_RECORD_DATE).asText(null));
        String gender        = root.path("gender").asText(null);
        String location      = root.path("location").asText(null);

        WeightRecord r = WeightRecord.builder()
                .galponId(galponId)
                .flockId(centralFlockId)
                .sampledBirdsCount(sampledBirds)
                .averageWeight(avgWeight)
                .ageDays(age)
                .recordDate(date != null ? date : LocalDate.now())
                .gender(gender)
                .location(location)
                .origin(ORIGIN_LOCAL)
                .syncStatus(SYNC_STATUS_SYNCED)
                .createdAt(OffsetDateTime.now())
                .build();
        weightRecordRepository.save(r);
        log.info("[SyncListener] Peso guardado — galponId={}, centralFlockId={}, localFlockId={}, gender={}, avg={}g",
                galponId, centralFlockId, localFlockId, gender, avgWeight);
    }

    private void processConsumption(JsonNode root, Long galponId) {
        var activeFlock = flockService.getActiveByGalpon(galponId);
        if (activeFlock.isEmpty()) {
            log.warn("[SyncListener] No hay parvada activa en central para galponId={} — consumo omitido", galponId);
            return;
        }
        Long centralFlockId = activeFlock.get().getId();
        Long localFlockId   = root.hasNonNull(FIELD_FLOCK_ID) ? root.get(FIELD_FLOCK_ID).asLong() : null;
        LocalDate date      = parseDate(root.path(FIELD_RECORD_DATE).asText(null));
        Double totalKg      = root.hasNonNull("totalConsumptionKg") ? root.get("totalConsumptionKg").asDouble() : null;

        ConsumptionRecord r = ConsumptionRecord.builder()
                .galponId(galponId)
                .flockId(centralFlockId)
                .consumptionDate(date != null ? date : LocalDate.now())
                .foodKg(totalKg)
                .waterLiters(null)
                .origin(ORIGIN_LOCAL)
                .syncStatus(SYNC_STATUS_SYNCED)
                .createdAt(OffsetDateTime.now())
                .build();
        consumptionRecordRepository.save(r);
        log.info("[SyncListener] Consumo guardado — galponId={}, centralFlockId={}, localFlockId={}, foodKg={}",
                galponId, centralFlockId, localFlockId, totalKg);
    }

    private void processActuatorState(JsonNode root, Long galponId) {
        String actuatorType = root.path("actuatorType").asText(null);
        Long actuatorId     = root.hasNonNull("actuatorId") ? root.get("actuatorId").asLong() : null;
        boolean state       = root.path("state").asBoolean(false);
        String estado       = state ? "ON" : "OFF";

        if (actuatorType == null || actuatorId == null) {
            log.warn("[SyncListener] Evento actuador sin tipo o ID");
            return;
        }

        switch (actuatorType.toUpperCase()) {
            case "EXTRACTOR" -> extractorRepository.findById(actuatorId).ifPresentOrElse(e -> {
                e.setEstado(estado);
                extractorRepository.save(e);
                log.info("[SyncListener] Extractor {} → {}", actuatorId, estado);
            }, () -> log.warn("[SyncListener] Extractor {} no encontrado en galpon {}", actuatorId, galponId));
            case "CRIADORA" -> criadoraRepository.findById(actuatorId).ifPresentOrElse(c -> {
                c.setEstado(estado);
                criadoraRepository.save(c);
                log.info("[SyncListener] Criadora {} → {}", actuatorId, estado);
            }, () -> log.warn("[SyncListener] Criadora {} no encontrada en galpon {}", actuatorId, galponId));
            case "BOMBA" -> bombaRepository.findById(actuatorId).ifPresentOrElse(b -> {
                b.setEstado(estado);
                bombaRepository.save(b);
                log.info("[SyncListener] Bomba {} → {}", actuatorId, estado);
            }, () -> log.warn("[SyncListener] Bomba {} no encontrada en galpon {}", actuatorId, galponId));
            default -> log.warn("[SyncListener] Tipo de actuador desconocido: {}", actuatorType);
        }
    }

    private static String entityTypeFor(String eventType) {
        if (eventType == null) return null;
        return switch (eventType) {
            case "MORTALITY_RECORDED"    -> "MORTALITY";
            case "WEIGHT_RECORDED"       -> "WEIGHT";
            case "CONSUMPTION_RECORDED"  -> "CONSUMPTION";
            case "ACTUATOR_STATE_CHANGED"-> "ACTUATOR_STATE";
            default -> eventType;
        };
    }

    private static UUID parseUUID(String s) {
        if (s == null || s.isBlank()) return null;
        try { return UUID.fromString(s); } catch (IllegalArgumentException e) { return null; }
    }

    private static LocalDate parseDate(String s) {
        if (s == null || s.isBlank()) return null;
        try { return LocalDate.parse(s); } catch (Exception e) { return null; }
    }
}
