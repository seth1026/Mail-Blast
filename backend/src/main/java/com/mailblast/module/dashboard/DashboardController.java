package com.mailblast.module.dashboard;

import com.mailblast.module.auth.model.User;
import com.mailblast.module.dashboard.dto.DashboardMetricsDto;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/metrics")
    public ResponseEntity<com.mailblast.common.dto.ApiResponse<DashboardMetricsDto>> getMetrics(@AuthenticationPrincipal User user) {
        DashboardMetricsDto metrics = dashboardService.getOrganizationMetrics(user.getOrganization().getId());
        return ResponseEntity.ok(com.mailblast.common.dto.ApiResponse.success(metrics));
    }
}
