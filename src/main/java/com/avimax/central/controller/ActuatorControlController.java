package com.avimax.central.controller;

import com.avimax.central.dto.EvaluationResultDto;
import com.avimax.central.dto.ManualActuatorCommandRequest;
import com.avimax.central.entity.ActuatorControlCommand;
import com.avimax.central.entity.SensorReading;
import com.avimax.central.service.ActuatorControlService;
import com.avimax.central.service.SensorReadingService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class ActuatorControlController {
    private final ActuatorControlService service;
    private final SensorReadingService sensorReadingService;

    public ActuatorControlController(ActuatorControlService service,
                                     SensorReadingService sensorReadingService) {
        this.service = service;
        this.sensorReadingService = sensorReadingService;
    }

    @PostMapping("/api/galpones/{galponId}/control/evaluate/latest")
    public ResponseEntity<EvaluationResultDto> evaluateLatest(@PathVariable Long galponId) {
        SensorReading reading = sensorReadingService.findLatest(galponId);
        if (reading == null) {
            throw new IllegalArgumentException("No hay lecturas registradas para el galpón " + galponId);
        }
        return ResponseEntity.ok(service.evaluateAndBuild(galponId, reading));
    }

    @GetMapping("/api/galpones/{galponId}/control/commands/pending")
    public ResponseEntity<List<ActuatorControlCommand>> pending(@PathVariable Long galponId) {
        return ResponseEntity.ok(service.pending(galponId));
    }

    @PostMapping("/api/control/commands/{commandId}/dispatch")
    public ResponseEntity<ActuatorControlCommand> dispatch(@PathVariable Long commandId) {
        return ResponseEntity.ok(service.dispatch(commandId));
    }

    @PostMapping("/api/galpones/{galponId}/control/manual")
    public ResponseEntity<ActuatorControlCommand> createManualCommand(
            @PathVariable Long galponId,
            @Valid @RequestBody ManualActuatorCommandRequest request) {
        return ResponseEntity.ok(service.createManualCommand(galponId, request));
    }
}
