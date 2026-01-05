package com.logichain.controller;

import com.logichain.service.AnalyticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
@Tag(name = "Analytics", description = "APIs for analytics and reporting")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(summary = "Get dashboard metrics")
    public ResponseEntity<Map<String, Object>> getDashboardMetrics() {
        return ResponseEntity.ok(analyticsService.getDashboardMetrics());
    }

    @GetMapping("/sales-trend")
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(summary = "Get sales trend")
    public ResponseEntity<Map<String, Object>> getMonthlySalesTrend(
            @RequestParam(defaultValue = "6") int months) {
        return ResponseEntity.ok(analyticsService.getMonthlySalesTrend(months));
    }

    @GetMapping("/inventory")
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(summary = "Get inventory analytics")
    public ResponseEntity<Map<String, Object>> getInventoryAnalytics() {
        return ResponseEntity.ok(analyticsService.getInventoryAnalytics());
    }

    @GetMapping("/performance")
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(summary = "Get supply chain performance")
    public ResponseEntity<Map<String, Object>> getSupplyChainPerformance() {
        return ResponseEntity.ok(analyticsService.getSupplyChainPerformance());
    }

    @GetMapping("/forecast")
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(summary = "Get forecasting data")
    public ResponseEntity<Map<String, Object>> getForecastingData() {
        return ResponseEntity.ok(analyticsService.getForecastingData());
    }

    @GetMapping("/kpis")
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(summary = "Get all KPIs")
    public ResponseEntity<Map<String, Object>> getAllKPIs() {
        Map<String, Object> dashboard = analyticsService.getDashboardMetrics();
        Map<String, Object> performance = analyticsService.getSupplyChainPerformance();
        Map<String, Object> inventory = analyticsService.getInventoryAnalytics();

        Map<String, Object> allKPIs = Map.of(
                "dashboardMetrics", dashboard,
                "performanceMetrics", performance,
                "inventoryMetrics", inventory
        );

        return ResponseEntity.ok(allKPIs);
    }
}