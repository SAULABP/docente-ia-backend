package com.docenteia.backend.controller;

import com.docenteia.backend.dto.DashboardDTO;
import com.docenteia.backend.service.DashboardService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    public DashboardDTO obtener() {
        return dashboardService.obtenerDashboard();
    }
}