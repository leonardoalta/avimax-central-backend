package com.avimax.central.service;

import com.avimax.central.dto.EvaluationResultDto;
import com.avimax.central.dto.ManualActuatorCommandRequest;
import com.avimax.central.entity.*;
import com.avimax.central.enums.ActuatorType;
import com.avimax.central.enums.CommandStatus;
import com.avimax.central.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class ActuatorControlService {

    private static final Logger log = LoggerFactory.getLogger(ActuatorControlService.class);

    private final ActuatorControlCommandRepository commandRepository;
    private final ExtractorProgrammingRepository extractorProgrammingRepository;
    private final CriadoraProgrammingRepository criadoraProgrammingRepository;
    private final BombaProgrammingRepository bombaProgrammingRepository;
    private final ExtractorRepository extractorRepository;
    private final CriadoraRepository criadoraRepository;
    private final BombaRepository bombaRepository;
    private final MqttCommandPublisherService mqttCommandPublisherService;

    @Autowired
    private GalponRepository galponRepository;

    @Autowired
    private GatewayRepository gatewayRepository;

    public ActuatorControlService(ActuatorControlCommandRepository commandRepository,
                                  ExtractorProgrammingRepository extractorProgrammingRepository,
                                  CriadoraProgrammingRepository criadoraProgrammingRepository,
                                  BombaProgrammingRepository bombaProgrammingRepository,
                                  ExtractorRepository extractorRepository,
                                  CriadoraRepository criadoraRepository,
                                  BombaRepository bombaRepository,
                                  MqttCommandPublisherService mqttCommandPublisherService) {
        this.commandRepository = commandRepository;
        this.extractorProgrammingRepository = extractorProgrammingRepository;
        this.criadoraProgrammingRepository = criadoraProgrammingRepository;
        this.bombaProgrammingRepository = bombaProgrammingRepository;
        this.extractorRepository = extractorRepository;
        this.criadoraRepository = criadoraRepository;
        this.bombaRepository = bombaRepository;
        this.mqttCommandPublisherService = mqttCommandPublisherService;
    }

    public List<ActuatorControlCommand> pending(Long galponId) {
        return commandRepository.findByGalponIdAndStatus(galponId, CommandStatus.PENDING);
    }

    public ActuatorControlCommand dispatch(Long commandId) {
        ActuatorControlCommand c = commandRepository.findById(commandId)
                .orElseThrow(() -> new IllegalArgumentException("Comando no encontrado: " + commandId));

        if (c.getStatus() != CommandStatus.PENDING) {
            throw new IllegalStateException(
                    "El comando " + commandId + " no está en estado PENDING (estado actual: " + c.getStatus() + ")");
        }

        // Publica el comando vía MQTT. Si falla, la excepción se propaga y el comando queda PENDING.
        mqttCommandPublisherService.publishCommand(c);

        c.setStatus(CommandStatus.SENT);
        c.setDispatchedAt(OffsetDateTime.now());
        return commandRepository.save(c);
    }

    public List<ActuatorControlCommand> onReading(Long galponId, Long gatewayId, Double temperature, Double humidity, Double nh3) {
        List<ActuatorControlCommand> created = new ArrayList<>();
        created.addAll(createCommandsForProgrammings(galponId, gatewayId, temperature, humidity, nh3,
                ActuatorType.EXTRACTOR, extractorProgrammingRepository.findByGalponIdAndActiveTrue(galponId)));
        created.addAll(createCommandsForProgrammings(galponId, gatewayId, temperature, humidity, nh3,
                ActuatorType.CRIADORA, criadoraProgrammingRepository.findByGalponIdAndActiveTrue(galponId)));
        created.addAll(createCommandsForProgrammings(galponId, gatewayId, temperature, humidity, nh3,
                ActuatorType.BOMBA, bombaProgrammingRepository.findByGalponIdAndActiveTrue(galponId)));
        return created;
    }

    public EvaluationResultDto evaluateAndBuild(Long galponId, SensorReading reading) {
        List<ActuatorControlCommand> generated = onReading(galponId, reading.getGatewayId(),
                reading.getTemperatureC(), reading.getHumidityPercent(), reading.getNh3Ppm());

        List<Extractor> extractors = extractorRepository.findByGalponId(galponId);
        List<Criadora> criadoras = criadoraRepository.findByGalponId(galponId);
        List<Bomba> bombas = bombaRepository.findByGalponId(galponId);

        EvaluationResultDto.CountsDto counts = new EvaluationResultDto.CountsDto(
                extractors.size(),
                (int) extractors.stream().filter(e -> "ON".equalsIgnoreCase(e.getEstado())).count(),
                criadoras.size(),
                (int) criadoras.stream().filter(e -> "ON".equalsIgnoreCase(e.getEstado())).count(),
                bombas.size(),
                (int) bombas.stream().filter(e -> "ON".equalsIgnoreCase(e.getEstado())).count()
        );

        List<EvaluationResultDto.SignalDto> signals = generated.stream()
                .map(c -> new EvaluationResultDto.SignalDto(
                        c.getId(),
                        c.getActuatorType() == null ? null : c.getActuatorType().name(),
                        c.getActuatorId(),
                        resolveActuatorName(c.getActuatorType(), c.getActuatorId(), extractors, criadoras, bombas),
                        c.getAction(),
                        c.getWorkDurationSeconds(),
                        c.getReason(),
                        c.getCreatedAt()
                ))
                .toList();

        return new EvaluationResultDto(OffsetDateTime.now(), galponId, reading.getGatewayId(),
                reading.getTemperatureC(), reading.getHumidityPercent(), reading.getNh3Ppm(),
                counts, signals);
    }

    public void onActuatorResponse(Long commandId, Long galponId, String status, String message, OffsetDateTime executedAt) {
        var commandOpt = commandRepository.findById(commandId);
        if (commandOpt.isEmpty()) {
            log.warn("onActuatorResponse: comando {} no encontrado — ignorando respuesta", commandId);
            return;
        }

        ActuatorControlCommand command = commandOpt.get();

        if (galponId != null && !command.getGalponId().equals(galponId)) {
            log.warn("onActuatorResponse: comando {} pertenece al galpon {} pero la respuesta indica galpon {} — ignorando",
                    commandId, command.getGalponId(), galponId);
            return;
        }

        if (command.getStatus() != CommandStatus.SENT) {
            log.warn("onActuatorResponse: comando {} no está en estado SENT (estado actual: {}) — ignorando respuesta",
                    commandId, command.getStatus());
            return;
        }

        if (!"EXECUTED".equalsIgnoreCase(status)) {
            log.warn("onActuatorResponse: estado recibido '{}' para comando {} no es EXECUTED — ignorando",
                    status, commandId);
            return;
        }

        command.setStatus(CommandStatus.EXECUTED);
        command.setExecutedAt(executedAt != null ? executedAt : OffsetDateTime.now());
        command.setResponseMessage(message);
        commandRepository.save(command);

        log.info("onActuatorResponse: comando {} marcado como EXECUTED (executedAt={})", commandId, command.getExecutedAt());
    }

    private List<ActuatorControlCommand> createCommandsForProgrammings(Long galponId, Long gatewayId,
            Double temperature, Double humidity, Double nh3, ActuatorType type, List<?> programmings) {
        List<ActuatorControlCommand> created = new ArrayList<>();
        for (Object obj : programmings) {
            ActuatorControlCommand c = null;
            if (type == ActuatorType.EXTRACTOR && obj instanceof ExtractorProgramming p
                    && conditionMatches(p.getTriggerCondition(), temperature, humidity, nh3)) {
                c = createIfNeeded(galponId, gatewayId, type, p.getActuatorId(), p.getAction(), p.getTriggerCondition(), null);
            } else if (type == ActuatorType.CRIADORA && obj instanceof CriadoraProgramming p
                    && conditionMatches(p.getTriggerCondition(), temperature, humidity, nh3)) {
                c = createIfNeeded(galponId, gatewayId, type, p.getActuatorId(), p.getAction(), p.getTriggerCondition(), null);
            } else if (type == ActuatorType.BOMBA && obj instanceof BombaProgramming p
                    && conditionMatches(p.getTriggerCondition(), temperature, humidity, nh3)) {
                c = createIfNeeded(galponId, gatewayId, type, p.getActuatorId(), p.getAction(), p.getTriggerCondition(), p.getWorkDurationSeconds());
            }
            if (c != null) created.add(c);
        }
        return created;
    }

    private ActuatorControlCommand createIfNeeded(Long galponId, Long gatewayId, ActuatorType type,
                                                   Long actuatorId, String action, String reason,
                                                   Integer workDurationSeconds) {
        // skip if the actuator is already in the desired state
        String currentEstado = getActuatorEstado(type, actuatorId);
        if (action != null && action.equalsIgnoreCase(currentEstado)) {
            return null;
        }
        boolean duplicate = commandRepository.findByGalponIdAndStatus(galponId, CommandStatus.PENDING).stream()
                .anyMatch(c -> c.getActuatorType() == type && c.getActuatorId().equals(actuatorId)
                        && action != null && action.equalsIgnoreCase(c.getAction()));
        if (duplicate) {
            return null;
        }
        ActuatorControlCommand command = ActuatorControlCommand.builder()
                .galponId(galponId).gatewayId(gatewayId).actuatorType(type).actuatorId(actuatorId)
                .action(action).reason(reason).status(CommandStatus.PENDING)
                .workDurationSeconds(workDurationSeconds).createdAt(OffsetDateTime.now())
                .retryCount(0)
                .build();
        return commandRepository.save(command);
    }

    private String getActuatorEstado(ActuatorType type, Long actuatorId) {
        if (type == null || actuatorId == null) return null;
        return switch (type) {
            case EXTRACTOR -> extractorRepository.findById(actuatorId).map(Extractor::getEstado).orElse(null);
            case CRIADORA -> criadoraRepository.findById(actuatorId).map(Criadora::getEstado).orElse(null);
            case BOMBA -> bombaRepository.findById(actuatorId).map(Bomba::getEstado).orElse(null);
        };
    }

    private String resolveActuatorName(ActuatorType type, Long actuatorId,
                                        List<Extractor> extractors, List<Criadora> criadoras, List<Bomba> bombas) {
        if (type == null || actuatorId == null) {
            return null;
        }
        return switch (type) {
            case EXTRACTOR -> extractors.stream().filter(e -> e.getId().equals(actuatorId))
                    .map(Extractor::getName).findFirst().orElse(null);
            case CRIADORA -> criadoras.stream().filter(c -> c.getId().equals(actuatorId))
                    .map(Criadora::getName).findFirst().orElse(null);
            case BOMBA -> bombas.stream().filter(b -> b.getId().equals(actuatorId))
                    .map(Bomba::getName).findFirst().orElse(null);
        };
    }

    public ActuatorControlCommand createManualCommand(Long galponId, ManualActuatorCommandRequest req) {
        galponRepository.findById(galponId)
                .orElseThrow(() -> new IllegalArgumentException("Galpón no encontrado: " + galponId));

        ActuatorType type;
        try {
            type = ActuatorType.valueOf(req.getActuatorType().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "actuatorType inválido: " + req.getActuatorType() + ". Válidos: EXTRACTOR, CRIADORA, BOMBA");
        }

        String action = req.getAction().toUpperCase();
        if (!"ON".equals(action) && !"OFF".equals(action)) {
            throw new IllegalArgumentException(
                    "action inválida: " + req.getAction() + ". Válidas: ON, OFF");
        }

        if (req.getWorkDurationSeconds() != null && req.getWorkDurationSeconds() <= 0) {
            throw new IllegalArgumentException("workDurationSeconds debe ser un valor positivo");
        }

        validateActuatorExists(type, req.getActuatorId());

        Long gatewayId = gatewayRepository.findByGalponId(galponId).stream()
                .findFirst().map(Gateway::getId).orElse(null);

        String reason = (req.getReason() != null && !req.getReason().isBlank())
                ? req.getReason() : "CONTROL_MANUAL";

        ActuatorControlCommand command = ActuatorControlCommand.builder()
                .galponId(galponId)
                .gatewayId(gatewayId)
                .actuatorType(type)
                .actuatorId(req.getActuatorId())
                .action(action)
                .reason(reason)
                .status(CommandStatus.PENDING)
                .workDurationSeconds(req.getWorkDurationSeconds())
                .createdAt(OffsetDateTime.now())
                .retryCount(0)
                .build();
        command = commandRepository.save(command);

        boolean shouldDispatch = req.getDispatchNow() == null || Boolean.TRUE.equals(req.getDispatchNow());
        if (shouldDispatch) {
            command = dispatch(command.getId());
        }

        return command;
    }

    private void validateActuatorExists(ActuatorType type, Long actuatorId) {
        boolean exists = switch (type) {
            case EXTRACTOR -> extractorRepository.existsById(actuatorId);
            case CRIADORA  -> criadoraRepository.existsById(actuatorId);
            case BOMBA     -> bombaRepository.existsById(actuatorId);
        };
        if (!exists) {
            throw new IllegalArgumentException(
                    "Actuador " + type + " con id=" + actuatorId + " no existe");
        }
    }

    private boolean conditionMatches(String triggerCondition, Double temperature, Double humidity, Double nh3) {
        if (triggerCondition == null) return false;
        String expr = triggerCondition.replace(" ", "").toUpperCase();
        Double value = null;
        if (expr.startsWith("TEMPERATURA") || expr.startsWith("TEMP")) value = temperature;
        else if (expr.startsWith("HUMEDAD")) value = humidity;
        else if (expr.startsWith("NH3") || expr.startsWith("AMONIACO")) value = nh3;
        if (value == null) return false;

        String op = expr.contains(">=") ? ">=" : expr.contains("<=") ? "<=" : expr.contains(">") ? ">" : expr.contains("<") ? "<" : expr.contains("=") ? "=" : null;
        if (op == null) return false;
        String[] parts = expr.split(java.util.regex.Pattern.quote(op));
        if (parts.length != 2) return false;
        try {
            double threshold = Double.parseDouble(parts[1].replace(",", "."));
            return switch (op) {
                case ">" -> value > threshold;
                case "<" -> value < threshold;
                case ">=" -> value >= threshold;
                case "<=" -> value <= threshold;
                case "=" -> Math.abs(value - threshold) < 0.0001;
                default -> false;
            };
        } catch (NumberFormatException ex) {
            return false;
        }
    }
}
