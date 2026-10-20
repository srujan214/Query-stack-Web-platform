package com.querystack.admin;

import com.querystack.admin.AdminDtos.PlatformOverviewStats;
import com.querystack.common.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin", description = "System administrator metrics and management")
public class AdminController {

    private final AdminAnalyticsService analyticsService;

    public AdminController(AdminAnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/overview")
    @Operation(summary = "Get platform overview analytics and time series data")
    public ResponseEntity<ApiResponse<PlatformOverviewStats>> getOverview() {
        return ResponseEntity.ok(ApiResponse.success(analyticsService.getOverviewStats()));
    }
}
