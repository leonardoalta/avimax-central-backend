package com.avimax.central.service;

import com.avimax.central.dto.ActuatorProgrammingRequest;
import com.avimax.central.dto.ActuatorProgrammingResponse;
import com.avimax.central.dto.BombaProgrammingDto;
import com.avimax.central.dto.CriadoraProgrammingDto;
import com.avimax.central.dto.ExtractorProgrammingDto;
import com.avimax.central.entity.ActuatorProgrammingSync;
import com.avimax.central.repository.ActuatorProgrammingSyncRepository;
import com.avimax.central.repository.BombaRepository;
import com.avimax.central.repository.CriadoraRepository;
import com.avimax.central.repository.ExtractorRepository;
import com.avimax.central.repository.GatewayRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;

@Service
@Transactional
public class ActuatorProgrammingSyncService {

    private static final Logger log = LoggerFactory.getLogger(ActuatorProgrammingSyncService.class);

    private static final String STATUS_PENDING = "PENDING";
    private static final String STATUS_SENT    = "SENT";
    private static final String TYPE_EXTRACTOR = "EXTRACTOR";
    private static final String TYPE_CRIADORA  = "CRIADORA";
    private static final String TYPE_BOMBA     = "BOMBA";

    private final ActuatorProgrammingSyncRepository syncRepository;
    private final ActuatorProgrammingService extractorProgrammingService;
    private final CriadoraService criadoraService;
    private final BombaService bombaService;
    private final MqttProgrammingPublisherService mqttPublisher;
    private final GatewayRepository gatewayRepository;
    private final GalponService galponService;

    @Autowired private ExtractorRepository extractorRepository;
    @Autowired private CriadoraRepository criadoraRepository;
    @Autowired private BombaRepository bombaRepository;

    public ActuatorProgrammingSyncService(ActuatorProgrammingSyncRepository syncRepository,
                                           ActuatorProgrammingService extractorProgrammingService,
                                           CriadoraService criadoraService,
                                           BombaService bombaService,
                                           MqttProgrammingPublisherService mqttPublisher,
                                           GatewayRepository gatewayRepository,
                                           GalponService galponService) {
        this.syncRepository = syncRepository;
        this.extractorProgrammingService = extractorProgrammingService;
        this.criadoraService = criadoraService;
        this.bombaService = bombaService;
        this.mqttPublisher = mqttPublisher;
        this.gatewayRepository = gatewayRepository;
        this.galponService = galponService;
    }

    public ActuatorProgrammingResponse createAndDispatch(Long galponId, String actuatorTypeStr,
                                                          Long actuatorId, ActuatorProgrammingRequest request) {
        galponService.findById(galponId)
                .orElseThrow(() -> new IllegalArgumentException("Galpón no encontrado: " + galponId));

        String upperType = actuatorTypeStr != null ? actuatorTypeStr.toUpperCase() : "";
        if (!TYPE_EXTRACTOR.equals(upperType) && !TYPE_CRIADORA.equals(upperType) && !TYPE_BOMBA.equals(upperType)) {
            throw new IllegalArgumentException(
                    "actuatorType inválido: " + actuatorTypeStr + ". Válidos: EXTRACTOR, CRIADORA, BOMBA");
        }

        validateActuatorExists(upperType, actuatorId);

        Long gatewayId = gatewayRepository.findByGalponId(galponId).stream()
                .findFirst().map(g -> g.getId()).orElse(null);

        // Actualizar programación central
        updateCentralProgramming(galponId, upperType, actuatorId, request);

        // Crear registro de sync
        OffsetDateTime now = OffsetDateTime.now();
        ActuatorProgrammingSync sync = ActuatorProgrammingSync.builder()
                .galponId(galponId)
                .gatewayId(gatewayId)
                .actuatorType(upperType)
                .actuatorId(actuatorId)
                .temperatureOn(request.getTemperatureOn())
                .temperatureOff(request.getTemperatureOff())
                .workDurationSeconds(request.getWorkDurationSeconds())
                .status(STATUS_PENDING)
                .createdAt(now)
                .retryCount(0)
                .build();
        sync = syncRepository.save(sync);

        boolean shouldDispatch = request.getDispatchNow() == null || Boolean.TRUE.equals(request.getDispatchNow());
        if (shouldDispatch) {
            mqttPublisher.publishProgramming(sync);
            sync.setStatus(STATUS_SENT);
            sync.setSentAt(OffsetDateTime.now());
            sync = syncRepository.save(sync);
            log.info("[ProgSync] Config {} despachada por MQTT — type={}, actuator={}", sync.getId(), upperType, actuatorId);
        } else {
            log.info("[ProgSync] Config {} creada en PENDING (sin despacho inmediato)", sync.getId());
        }

        return toResponse(sync);
    }

    private void validateActuatorExists(String upperType, Long actuatorId) {
        boolean exists = switch (upperType) {
            case TYPE_EXTRACTOR -> extractorRepository.existsById(actuatorId);
            case TYPE_CRIADORA  -> criadoraRepository.existsById(actuatorId);
            case TYPE_BOMBA     -> bombaRepository.existsById(actuatorId);
            default -> false;
        };
        if (!exists) {
            throw new IllegalArgumentException("Actuador " + upperType + " con id=" + actuatorId + " no existe");
        }
    }

    private void updateCentralProgramming(Long galponId, String upperType, Long actuatorId,
                                           ActuatorProgrammingRequest request) {
        switch (upperType) {
            case TYPE_EXTRACTOR -> {
                ExtractorProgrammingDto dto = new ExtractorProgrammingDto();
                dto.setTemperatureOn(request.getTemperatureOn());
                dto.setTemperatureOff(request.getTemperatureOff());
                extractorProgrammingService.updateProgramming(galponId, actuatorId, dto);
            }
            case TYPE_CRIADORA -> {
                CriadoraProgrammingDto dto = new CriadoraProgrammingDto();
                dto.setTemperatureOn(request.getTemperatureOn());
                dto.setTemperatureOff(request.getTemperatureOff());
                criadoraService.updateProgramming(galponId, actuatorId, dto);
            }
            case TYPE_BOMBA -> {
                BombaProgrammingDto dto = new BombaProgrammingDto();
                dto.setTemperatureOn(request.getTemperatureOn());
                dto.setTemperatureOff(request.getTemperatureOff());
                dto.setWorkDurationSeconds(request.getWorkDurationSeconds());
                bombaService.updateProgramming(galponId, actuatorId, dto);
            }
            default -> throw new IllegalArgumentException("Tipo no soportado: " + upperType);
        }
    }

    private ActuatorProgrammingResponse toResponse(ActuatorProgrammingSync sync) {
        return new ActuatorProgrammingResponse(
                sync.getId(),
                sync.getGalponId(),
                sync.getGatewayId(),
                sync.getActuatorType(),
                sync.getActuatorId(),
                sync.getTemperatureOn(),
                sync.getTemperatureOff(),
                sync.getWorkDurationSeconds(),
                sync.getStatus(),
                sync.getMessage(),
                sync.getCreatedAt(),
                sync.getSentAt(),
                sync.getAppliedAt()
        );
    }
}
