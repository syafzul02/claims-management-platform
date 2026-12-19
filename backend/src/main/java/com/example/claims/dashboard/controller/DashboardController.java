package com.example.claims.dashboard.controller;

import com.example.claims.dashboard.dto.DashboardResponse;
import com.example.claims.dashboard.service.DashboardService;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/staff/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(
            DashboardService dashboardService
    ) {

        this.dashboardService = dashboardService;
    }

    @GetMapping("/summary")
    public DashboardResponse getSummary() {

        return dashboardService.getSummary();
    }
}