package com.avimax.central.service;

import com.avimax.central.dto.ProvisioningActuatorRequest;
import com.avimax.central.dto.ProvisioningGalponRequest;
import com.avimax.central.dto.ProvisioningGalponResponse;
import com.avimax.central.dto.ProvisioningGalponResponse.CreatedResources;
import com.avimax.central.dto.ProvisioningSensorRequest;
import com.avimax.central.dto.ProvisioningSummaryResponse;
import com.avimax.central.entity.*;
import com.avimax.central.enums.*;
import com.avimax.central.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.OffsetDateTime;
import java.util.*;

@Service
public class ProvisioningService {

    private static final String ESTADO_OFF = "OFF";
    private static final String GATEWAY_TIPO = "RASPBERRY_PI";
    private static final String DEFAULT_MQTT_URL = "tcp://localhost:1883";

    private final GalponRepository galponRepository;
    private final GatewayRepository gatewayRepository;
    private final SensorRepository sensorRepository;
    private final ExtractorRepository extractorRepository;
    private final CriadoraRepository criadoraRepository;
    private final BombaRepository bombaRepository;
    private final AlarmRuleRepository alarmRuleRepository;

    public ProvisioningService(GalponRepository galponRepository,
                               GatewayRepository gatewayRepository,
                               SensorRepository sensorRepository,
                               ExtractorRepository extractorRepository,
                               CriadoraRepository criadoraRepository,
                               BombaRepository bombaRepository,
                               AlarmRuleRepository alarmRuleRepository) {
        this.galponRepository = galponRepository;
        this.gatewayRepository = gatewayRepository;
        this.sensorRepository = sensorRepository;
        this.extractorRepository = extractorRepository;
        this.criadoraRepository = criadoraRepository;
        this.bombaRepository = bombaRepository;
        this.alarmRuleRepository = alarmRuleRepository;
    }

    @Transactional
    public ProvisioningGalponResponse provision(ProvisioningGalponRequest req) {
        validate(req);

        OffsetDateTime now = OffsetDateTime.now();
        String brokerUrl = req.mqttBrokerUrl() != null ? req.mqttBrokerUrl() : DEFAULT_MQTT_URL;

        Galpon galpon = galponRepository.save(Galpon.builder()
                .codigo(req.code())
                .nombre(req.name())
                .ubicacion(req.location())
                .estado(GalponEstado.ACTIVO)
                .createdAt(now)
                .updatedAt(now)
                .build());

        Gateway gateway = gatewayRepository.save(Gateway.builder()
                .galponId(galpon.getId())
                .gatewayCode(req.gatewayCode())
                .nombre(req.gatewayName() != null ? req.gatewayName() : req.gatewayCode())
                .tipo(GATEWAY_TIPO)
                .estado(GatewayEstado.SIN_DATOS)
                .ultimaConexion(now)
                .createdAt(now)
                .build());

        int sensorCount = createSensors(req.sensors(), gateway.getId(), now);
        CreatedResources resources = createActuatorsAndRules(req, galpon.getId(), now);

        int totalSensors = sensorCount;
        CreatedResources full = new CreatedResources(
                totalSensors,
                resources.extractors(),
                resources.criadoras(),
                resources.bombas(),
                resources.defaultRules());

        return buildResponse(galpon, gateway, brokerUrl, full);
    }

    public ProvisioningGalponResponse getProvisioning(Long galponId) {
        Galpon galpon = galponRepository.findById(galponId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Galpón no encontrado: " + galponId));
        Gateway gateway = gatewayRepository.findByGalponId(galponId).stream()
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Gateway no encontrado para galpón: " + galponId));

        int sensors = (int) sensorRepository.findByGatewayId(gateway.getId()).size();
        int extractors = extractorRepository.findByGalponId(galponId).size();
        int criadoras = criadoraRepository.findByGalponId(galponId).size();
        int bombas = bombaRepository.findByGalponId(galponId).size();
        int rules = alarmRuleRepository.findByGalponId(galponId).size();

        CreatedResources resources = new CreatedResources(sensors, extractors, criadoras, bombas, rules);
        return buildResponse(galpon, gateway, DEFAULT_MQTT_URL, resources);
    }

    public List<ProvisioningSummaryResponse> listAll() {
        List<Galpon> galpones = galponRepository.findAll();
        List<ProvisioningSummaryResponse> result = new ArrayList<>();
        for (Galpon g : galpones) {
            String gwCode = gatewayRepository.findByGalponId(g.getId()).stream()
                    .findFirst()
                    .map(Gateway::getGatewayCode)
                    .orElse(null);
            result.add(new ProvisioningSummaryResponse(g.getId(), g.getCodigo(), g.getNombre(), gwCode));
        }
        return result;
    }

    private void validate(ProvisioningGalponRequest req) {
        if (req.name() == null || req.name().isBlank()) {
            throw new IllegalArgumentException("El nombre del galpón es obligatorio");
        }
        if (req.code() == null || req.code().isBlank()) {
            throw new IllegalArgumentException("El código del galpón es obligatorio");
        }
        if (req.gatewayCode() == null || req.gatewayCode().isBlank()) {
            throw new IllegalArgumentException("El gatewayCode es obligatorio");
        }
        if (galponRepository.existsByCodigo(req.code())) {
            throw new IllegalArgumentException("Ya existe un galpón con code " + req.code());
        }
        if (gatewayRepository.existsByGatewayCode(req.gatewayCode())) {
            throw new IllegalArgumentException("Ya existe un gateway con code " + req.gatewayCode());
        }
        if (req.actuators() != null) {
            ProvisioningActuatorRequest act = req.actuators();
            if (act.extractors() < 0 || act.criadoras() < 0 || act.bombas() < 0) {
                throw new IllegalArgumentException("El número de actuadores no puede ser negativo");
            }
        }
        if (req.sensors() != null) {
            for (ProvisioningSensorRequest s : req.sensors()) {
                if (s.type() == null || s.type().isBlank()) {
                    throw new IllegalArgumentException("Cada sensor debe tener un type válido");
                }
            }
        }
    }

    private int createSensors(List<ProvisioningSensorRequest> sensors, Long gatewayId, OffsetDateTime now) {
        if (sensors == null || sensors.isEmpty()) return 0;
        for (ProvisioningSensorRequest s : sensors) {
            sensorRepository.save(Sensor.builder()
                    .gatewayId(gatewayId)
                    .codigo(s.code())
                    .nombre(s.name())
                    .tipo(s.type())
                    .unidad(s.unit())
                    .estado(SensorEstado.SIN_DATOS)
                    .createdAt(now)
                    .build());
        }
        return sensors.size();
    }

    private CreatedResources createActuatorsAndRules(ProvisioningGalponRequest req,
                                                      Long galponId, OffsetDateTime now) {
        int extractorCount = 0;
        int criadoraCount = 0;
        int bombaCount = 0;

        if (req.actuators() != null) {
            extractorCount = createExtractors(galponId, req.actuators().extractors(), now);
            criadoraCount = createCriadoras(galponId, req.actuators().criadoras(), now);
            bombaCount = createBombas(galponId, req.actuators().bombas(), now);
        }

        int ruleCount = 0;
        if (req.createDefaultRules()) {
            ruleCount = createDefaultRules(galponId, req.sensors(), now);
        }

        return new CreatedResources(0, extractorCount, criadoraCount, bombaCount, ruleCount);
    }

    private int createExtractors(Long galponId, int count, OffsetDateTime now) {
        for (int i = 1; i <= count; i++) {
            extractorRepository.save(Extractor.builder()
                    .galponId(galponId)
                    .name("Extractor " + i)
                    .codeName("EXT-" + String.format("%02d", i))
                    .estado(ESTADO_OFF)
                    .createdAt(now)
                    .build());
        }
        return count;
    }

    private int createCriadoras(Long galponId, int count, OffsetDateTime now) {
        for (int i = 1; i <= count; i++) {
            criadoraRepository.save(Criadora.builder()
                    .galponId(galponId)
                    .name("Criadora " + i)
                    .codeName("CRI-" + String.format("%02d", i))
                    .estado(ESTADO_OFF)
                    .createdAt(now)
                    .build());
        }
        return count;
    }

    private int createBombas(Long galponId, int count, OffsetDateTime now) {
        for (int i = 1; i <= count; i++) {
            bombaRepository.save(Bomba.builder()
                    .galponId(galponId)
                    .name("Bomba " + i)
                    .codeName("BOM-" + String.format("%02d", i))
                    .estado(ESTADO_OFF)
                    .createdAt(now)
                    .build());
        }
        return count;
    }

    private int createDefaultRules(Long galponId, List<ProvisioningSensorRequest> sensors,
                                    OffsetDateTime now) {
        Set<String> types = new HashSet<>();
        if (sensors != null) {
            for (ProvisioningSensorRequest s : sensors) {
                if (s.type() != null) types.add(s.type().toUpperCase());
            }
        }

        List<AlarmRule> rules = new ArrayList<>();

        if (types.isEmpty() || types.contains("TEMPERATURA")) {
            rules.add(buildRule(galponId, "Temperatura alta", "TEMPERATURA",
                    "MAYOR_QUE", 35.0, "°C", 60, AlarmSeverity.ALTA,
                    "Temperatura superior al umbral", now));
            rules.add(buildRule(galponId, "Temperatura baja", "TEMPERATURA",
                    "MENOR_QUE", 20.0, "°C", 60, AlarmSeverity.MEDIA,
                    "Temperatura inferior al umbral", now));
        }
        if (types.isEmpty() || types.contains("HUMEDAD")) {
            rules.add(buildRule(galponId, "Humedad alta", "HUMEDAD",
                    "MAYOR_QUE", 75.0, "%", 60, AlarmSeverity.MEDIA,
                    "Humedad superior al umbral", now));
        }
        if (types.isEmpty() || types.contains("NH3")) {
            rules.add(buildRule(galponId, "Amoniaco alto", "NH3",
                    "MAYOR_QUE", 15.0, "ppm", 60, AlarmSeverity.CRITICA,
                    "Amoniaco superior al umbral", now));
        }

        alarmRuleRepository.saveAll(rules);
        return rules.size();
    }

    private AlarmRule buildRule(Long galponId, String name, String variable,
                                 String conditionType, Double threshold, String unit,
                                 int minDurationSecs, AlarmSeverity severity,
                                 String message, OffsetDateTime now) {
        return AlarmRule.builder()
                .galponId(galponId)
                .name(name)
                .variable(variable)
                .conditionType(conditionType)
                .threshold(threshold)
                .unit(unit)
                .minimumDurationSeconds(minDurationSecs)
                .severity(severity)
                .message(message)
                .active(true)
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    private ProvisioningGalponResponse buildResponse(Galpon galpon, Gateway gateway,
                                                      String brokerUrl, CreatedResources resources) {
        Long gid = galpon.getId();
        String gwCode = gateway.getGatewayCode();

        Map<String, String> env = new LinkedHashMap<>();
        env.put("GALPON_ID", String.valueOf(gid));
        env.put("GATEWAY_ID", gwCode);
        env.put("MQTT_BROKER_URL", brokerUrl);

        String runCmd = "SERVER_PORT=8081 GALPON_ID=" + gid
                + " GATEWAY_ID=" + gwCode
                + " MQTT_BROKER_URL=" + brokerUrl
                + " mvn spring-boot:run";

        Map<String, String> topics = new LinkedHashMap<>();
        String base = "avicola/galpon/" + gid;
        topics.put("readings", base + "/lecturas");
        topics.put("commands", base + "/actuadores/cmd");
        topics.put("responses", base + "/actuadores/respuestas");
        topics.put("sync", base + "/sync/#");
        topics.put("programming", base + "/config/programming");
        topics.put("programmingAck", base + "/config/programming/ack");

        return new ProvisioningGalponResponse(
                gid,
                galpon.getCodigo(),
                galpon.getNombre(),
                gateway.getId(),
                gwCode,
                brokerUrl,
                env,
                runCmd,
                topics,
                resources);
    }
}
