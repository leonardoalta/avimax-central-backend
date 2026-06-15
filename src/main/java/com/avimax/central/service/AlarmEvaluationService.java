package com.avimax.central.service;

import com.avimax.central.entity.Alarm;
import com.avimax.central.entity.AlarmEvent;
import com.avimax.central.entity.AlarmRule;
import com.avimax.central.enums.AlarmSeverity;
import com.avimax.central.enums.AlarmStatus;
import com.avimax.central.repository.AlarmEventRepository;
import com.avimax.central.repository.AlarmRepository;
import com.avimax.central.repository.AlarmRuleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

@Service
@Transactional
public class AlarmEvaluationService {
    private final AlarmRuleRepository ruleRepository;
    private final AlarmRepository alarmRepository;
    private final AlarmEventRepository alarmEventRepository;
    private final MqttCommandPublisherService mqttCommandPublisherService;

    public AlarmEvaluationService(AlarmRuleRepository ruleRepository,
                                  AlarmRepository alarmRepository,
                                  AlarmEventRepository alarmEventRepository,
                                  MqttCommandPublisherService mqttCommandPublisherService) {
        this.ruleRepository = ruleRepository;
        this.alarmRepository = alarmRepository;
        this.alarmEventRepository = alarmEventRepository;
        this.mqttCommandPublisherService = mqttCommandPublisherService;
    }

    public void evaluate(Long galponId, Double temperature, Double humidity, Double nh3) {
        for (AlarmRule rule : ruleRepository.findAll()) {
            if (!Boolean.TRUE.equals(rule.getActive())) {
                continue;
            }
            if (rule.getGalponId() != null && !rule.getGalponId().equals(galponId)) {
                continue;
            }
            Double value = valueFor(rule.getVariable(), temperature, humidity, nh3);
            if (value == null) {
                continue;
            }
            boolean matches = matches(rule.getConditionType(), value, rule.getThreshold());
            Alarm current = alarmRepository.findByRuleIdAndGalponIdAndStatus(rule.getId(), galponId, AlarmStatus.ACTIVA)
                    .orElseGet(() -> alarmRepository.findByRuleIdAndGalponIdAndStatus(rule.getId(), galponId, AlarmStatus.RECONOCIDA).orElse(null));

            if (matches && current == null) {
                Alarm created = Alarm.builder()
                        .galponId(galponId)
                        .ruleId(rule.getId())
                        .variable(rule.getVariable())
                        .detectedValue(value)
                        .threshold(rule.getThreshold())
                        .severity(rule.getSeverity() == null ? AlarmSeverity.MEDIA : rule.getSeverity())
                        .message(rule.getMessage())
                        .status(AlarmStatus.ACTIVA)
                        .activatedAt(OffsetDateTime.now())
                        .build();
                Alarm saved = alarmRepository.save(created);
                alarmEventRepository.save(AlarmEvent.builder()
                        .alarmId(saved.getId())
                        .eventType("ALARM_ACTIVATED")
                        .previousStatus(null)
                        .newStatus(saved.getStatus().name())
                        .description(rule.getMessage())
                        .eventAt(OffsetDateTime.now())
                        .build());
                try {
                    mqttCommandPublisherService.publishAlarm(saved, galponId);
                } catch (Exception ignored) {
                }
            } else if (!matches && current != null && current.getStatus() == AlarmStatus.ACTIVA) {
                AlarmStatus prev = current.getStatus();
                current.setStatus(AlarmStatus.RESUELTA);
                current.setResolvedAt(OffsetDateTime.now());
                alarmRepository.save(current);
                alarmEventRepository.save(AlarmEvent.builder()
                        .alarmId(current.getId())
                        .eventType("ALARM_RESOLVED")
                        .previousStatus(prev.name())
                        .newStatus(current.getStatus().name())
                        .description("Condition no longer met")
                        .eventAt(OffsetDateTime.now())
                        .build());
            }
        }
    }

    private Double valueFor(String variable, Double temperature, Double humidity, Double nh3) {
        if (variable == null) return null;
        String normalized = variable.trim().toUpperCase();
        return switch (normalized) {
            case "TEMPERATURA", "TEMPERATURE", "TEMP" -> temperature;
            case "HUMEDAD", "HUMEDAD_RELATIVA", "HUMIDITY" -> humidity;
            case "NH3", "AMONIACO" -> nh3;
            default -> null;
        };
    }

    private boolean matches(String conditionType, Double value, Double threshold) {
        if (conditionType == null || threshold == null || value == null) return false;
        return switch (conditionType.trim().toUpperCase()) {
            case "MAYOR_QUE" -> value > threshold;
            case "MENOR_QUE" -> value < threshold;
            case "IGUAL_A" -> Math.abs(value - threshold) < 0.0001;
            case "RANGO" -> value >= threshold;
            default -> false;
        };
    }
}
