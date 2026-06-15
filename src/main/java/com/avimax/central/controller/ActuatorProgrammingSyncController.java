package com.avimax.central.controller;

import com.avimax.central.dto.ActuatorProgrammingRequest;
import com.avimax.central.dto.ActuatorProgrammingResponse;
import com.avimax.central.service.ActuatorProgrammingSyncService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class ActuatorProgrammingSyncController {

    private final ActuatorProgrammingSyncService service;

    public ActuatorProgrammingSyncController(ActuatorProgrammingSyncService service) {
        this.service = service;
    }

    @PutMapping("/api/galpones/{galponId}/actuadores/{actuatorType}/{actuatorId}/programming")
    public ResponseEntity<ActuatorProgrammingResponse> updateProgramming(
            @PathVariable Long galponId,
            @PathVariable String actuatorType,
            @PathVariable Long actuatorId,
            @Valid @RequestBody ActuatorProgrammingRequest request) {
        return ResponseEntity.ok(service.createAndDispatch(galponId, actuatorType, actuatorId, request));
    }
}
