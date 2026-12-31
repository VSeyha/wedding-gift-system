package com.wedding.dashboard.controller;

import com.wedding.auth.service.OperatorPrincipal;
import com.wedding.dashboard.dto.DashboardStatsResponse;
import com.wedding.dashboard.service.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/wedding-gifts/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    public ResponseEntity<DashboardStatsResponse> getDashboardStats(
            @AuthenticationPrincipal OperatorPrincipal principal
    ) {
        boolean isAdmin = principal != null && "ADMIN".equalsIgnoreCase(principal.getRole());
        return ResponseEntity.ok(dashboardService.getDashboardStats(isAdmin));
    }
}
