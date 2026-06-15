package com.avimax.central.controller;

import com.avimax.central.dto.ProvisioningGalponRequest;
import com.avimax.central.dto.ProvisioningGalponResponse;
import com.avimax.central.dto.ProvisioningSummaryResponse;
import com.avimax.central.service.ProvisioningService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/provisioning/galpones")
public class ProvisioningController {

    private final ProvisioningService provisioningService;

    public ProvisioningController(ProvisioningService provisioningService) {
        this.provisioningService = provisioningService;
    }

    @PostMapping
    public ResponseEntity<ProvisioningGalponResponse> provision(
            @RequestBody ProvisioningGalponRequest request) {
        ProvisioningGalponResponse response = provisioningService.provision(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{galponId}")
    public ResponseEntity<ProvisioningGalponResponse> getProvisioning(
            @PathVariable Long galponId) {
        return ResponseEntity.ok(provisioningService.getProvisioning(galponId));
    }

    @GetMapping
    public ResponseEntity<List<ProvisioningSummaryResponse>> listAll() {
        return ResponseEntity.ok(provisioningService.listAll());
    }
}
