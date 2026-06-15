package com.avimax.central.service;

import com.avimax.central.dto.AlarmRuleDto;
import com.avimax.central.entity.Alarm;
import com.avimax.central.entity.AlarmEvent;
import com.avimax.central.entity.AlarmRule;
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
public class AlarmService {
    private final AlarmRuleRepository ruleRepository;
    private final AlarmRepository alarmRepository;
    private final AlarmEventRepository eventRepository;

    public AlarmService(AlarmRuleRepository ruleRepository, AlarmRepository alarmRepository, AlarmEventRepository eventRepository) {
        this.ruleRepository = ruleRepository;
        this.alarmRepository = alarmRepository;
        this.eventRepository = eventRepository;
    }

    public AlarmRule createRule(AlarmRuleDto dto) {
        AlarmRule r = AlarmRule.builder()
                .galponId(dto.getGalponId())
                .name(dto.getName())
                .variable(dto.getVariable())
                .conditionType(dto.getConditionType())
                .threshold(dto.getThreshold())
                .unit(dto.getUnit())
                .minimumDurationSeconds(dto.getMinimumDurationSeconds())
                .severity(dto.getSeverity())
                .message(dto.getMessage())
                .active(dto.getActive())
                .createdAt(OffsetDateTime.now())
                .updatedAt(OffsetDateTime.now())
                .build();
        return ruleRepository.save(r);
    }

    public List<AlarmRule> listRules() { return ruleRepository.findAll(); }

    public AlarmRule updateRule(Long id, AlarmRuleDto dto) {
        AlarmRule r = ruleRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Alarm rule not found"));
        r.setGalponId(dto.getGalponId());
        r.setName(dto.getName());
        r.setVariable(dto.getVariable());
        r.setConditionType(dto.getConditionType());
        r.setThreshold(dto.getThreshold());
        r.setUnit(dto.getUnit());
        r.setMinimumDurationSeconds(dto.getMinimumDurationSeconds());
        r.setSeverity(dto.getSeverity());
        r.setMessage(dto.getMessage());
        r.setActive(dto.getActive());
        r.setUpdatedAt(OffsetDateTime.now());
        return ruleRepository.save(r);
    }

    public AlarmRule setActive(Long id, boolean active) {
        AlarmRule r = ruleRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Alarm rule not found"));
        r.setActive(active);
        r.setUpdatedAt(OffsetDateTime.now());
        return ruleRepository.save(r);
    }

    public List<Alarm> listAlarmsByGalpon(Long galponId) { return alarmRepository.findByGalponIdOrderByActivatedAtDesc(galponId); }
    public List<Alarm> activeAlarms() { return alarmRepository.findByStatusOrderByActivatedAtDesc(AlarmStatus.ACTIVA); }
    public List<Alarm> history() { return alarmRepository.findAll(); }
    public List<AlarmEvent> events(Long alarmId) { return eventRepository.findByAlarmIdOrderByEventAtDesc(alarmId); }

    public Alarm acknowledge(Long alarmId) {
        Alarm a = alarmRepository.findById(alarmId).orElseThrow(() -> new IllegalArgumentException("Alarm not found"));
        AlarmStatus prev = a.getStatus();
        a.setStatus(AlarmStatus.RECONOCIDA);
        a.setAcknowledgedAt(OffsetDateTime.now());
        alarmRepository.save(a);
        eventRepository.save(AlarmEvent.builder().alarmId(alarmId).eventType("ACK").previousStatus(prev.name()).newStatus(a.getStatus().name()).description("Alarm acknowledged").eventAt(OffsetDateTime.now()).build());
        return a;
    }

    public Alarm close(Long alarmId) {
        Alarm a = alarmRepository.findById(alarmId).orElseThrow(() -> new IllegalArgumentException("Alarm not found"));
        AlarmStatus prev = a.getStatus();
        a.setStatus(AlarmStatus.CERRADA);
        a.setClosedAt(OffsetDateTime.now());
        alarmRepository.save(a);
        eventRepository.save(AlarmEvent.builder().alarmId(alarmId).eventType("CLOSE").previousStatus(prev.name()).newStatus(a.getStatus().name()).description("Alarm closed").eventAt(OffsetDateTime.now()).build());
        return a;
    }
}
