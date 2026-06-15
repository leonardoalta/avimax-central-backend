package com.avimax.central.controller;

import com.avimax.central.service.GalponService;
import com.avimax.central.service.DashboardService;
import com.avimax.central.dto.DashboardGeneralDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/general")
    public ResponseEntity<DashboardGeneralDto> general() {
        return ResponseEntity.ok(dashboardService.general());
    }
}
