package com.avimax.central.controller;

import com.avimax.central.dto.AlarmRuleDto;
import com.avimax.central.entity.Alarm;
import com.avimax.central.entity.AlarmEvent;
import com.avimax.central.entity.AlarmRule;
import com.avimax.central.service.AlarmService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/alarms")
public class AlarmController {
    private final AlarmService service;

    public AlarmController(AlarmService service) { this.service = service; }

    @PostMapping("/rules")
    public ResponseEntity<AlarmRule> createRule(@RequestBody AlarmRuleDto dto) { return ResponseEntity.ok(service.createRule(dto)); }
    @GetMapping("/rules")
    public ResponseEntity<List<AlarmRule>> listRules() { return ResponseEntity.ok(service.listRules()); }
    @PutMapping("/rules/{ruleId}")
    public ResponseEntity<AlarmRule> updateRule(@PathVariable Long ruleId, @RequestBody AlarmRuleDto dto) { return ResponseEntity.ok(service.updateRule(ruleId, dto)); }
    @PatchMapping("/rules/{ruleId}/active")
    public ResponseEntity<AlarmRule> setActive(@PathVariable Long ruleId, @RequestParam boolean active) { return ResponseEntity.ok(service.setActive(ruleId, active)); }

    @GetMapping
    public ResponseEntity<List<Alarm>> list(@RequestParam(name = "galpon_id", required = false) Long galponId,
                                            @RequestParam(name = "estado", required = false) String estado) {
        if (galponId != null) return ResponseEntity.ok(service.listAlarmsByGalpon(galponId));
        if (estado != null && estado.equalsIgnoreCase("ACTIVA")) return ResponseEntity.ok(service.activeAlarms());
        return ResponseEntity.ok(service.history());
    }

    @GetMapping("/active")
    public ResponseEntity<List<Alarm>> active() { return ResponseEntity.ok(service.activeAlarms()); }
    @GetMapping("/history")
    public ResponseEntity<List<Alarm>> history() { return ResponseEntity.ok(service.history()); }
    @GetMapping("/{alarmId}/events")
    public ResponseEntity<List<AlarmEvent>> events(@PathVariable Long alarmId) { return ResponseEntity.ok(service.events(alarmId)); }
    @PostMapping("/{alarmId}/acknowledge")
    public ResponseEntity<Alarm> ack(@PathVariable Long alarmId) { return ResponseEntity.ok(service.acknowledge(alarmId)); }
    @PostMapping("/{alarmId}/close")
    public ResponseEntity<Alarm> close(@PathVariable Long alarmId) { return ResponseEntity.ok(service.close(alarmId)); }
}
