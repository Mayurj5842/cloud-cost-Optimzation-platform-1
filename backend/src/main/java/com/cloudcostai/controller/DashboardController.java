package com.cloudcostai.controller;

import com.cloudcostai.dto.*;
import com.cloudcostai.service.DashboardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for Dashboard endpoints.
 * Provides APIs for frontend to fetch cloud cost data, recommendations, and alerts.
 * 
 * Endpoint Structure:
 * GET /api/dashboard - Get complete dashboard summary
 * GET /api/dashboard/account/{accountId} - Get summary for specific account
 * GET /api/dashboard/services/{accountId} - Get cloud services breakdown
 * GET /api/dashboard/cost-history/{accountId} - Get monthly cost trends
 * GET /api/dashboard/recommendations/{accountId} - Get cost optimization recommendations
 * GET /api/dashboard/alerts/{accountId} - Get budget alerts
 */
@Slf4j
@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174", "http://localhost:3000"}, allowedHeaders = "*")
public class DashboardController {

    private final DashboardService dashboardService;

    /**
     * Get complete dashboard summary for the first AWS account.
     * This endpoint aggregates all dashboard data in a single response.
     * 
     * @return DashboardSummaryDTO with account, services, costs, recommendations, and alerts
     */
    @GetMapping
    public ResponseEntity<DashboardSummaryDTO> getDashboard() {
        log.info("Fetching dashboard summary");
        try {
            DashboardSummaryDTO dashboard = dashboardService.getDashboardSummary();
            return ResponseEntity.ok(dashboard);
        } catch (Exception e) {
            log.error("Error fetching dashboard", e);
            return ResponseEntity.status(500).body(null);
        }
    }

    /**
     * Get complete dashboard summary for a specific AWS account.
     * 
     * @param accountId the AWS account ID
     * @return DashboardSummaryDTO with all account data
     */
    @GetMapping("/account/{accountId}")
    public ResponseEntity<DashboardSummaryDTO> getDashboardByAccountId(@PathVariable Long accountId) {
        log.info("Fetching dashboard for account: {}", accountId);
        try {
            DashboardSummaryDTO dashboard = dashboardService.getDashboardSummaryByAccountId(accountId);
            return ResponseEntity.ok(dashboard);
        } catch (Exception e) {
            log.error("Error fetching dashboard for account {}", accountId, e);
            return ResponseEntity.status(500).body(null);
        }
    }

    /**
     * Get all cloud services breakdown for an account.
     * Returns individual service costs and resource counts.
     * 
     * @param accountId the AWS account ID
     * @return List of CloudServiceDTO
     */
    @GetMapping("/services/{accountId}")
    public ResponseEntity<List<CloudServiceDTO>> getServices(@PathVariable Long accountId) {
        log.info("Fetching services for account: {}", accountId);
        try {
            List<CloudServiceDTO> services = dashboardService.getServicesByAccountId(accountId);
            return ResponseEntity.ok(services);
        } catch (Exception e) {
            log.error("Error fetching services for account {}", accountId, e);
            return ResponseEntity.status(500).body(null);
        }
    }

    /**
     * Get monthly cost history (last 12 months) for an account.
     * Used for trend analysis and cost charts.
     * 
     * @param accountId the AWS account ID
     * @return List of MonthlyCostHistoryDTO ordered by month descending
     */
    @GetMapping("/cost-history/{accountId}")
    public ResponseEntity<List<MonthlyCostHistoryDTO>> getCostHistory(@PathVariable Long accountId) {
        log.info("Fetching cost history for account: {}", accountId);
        try {
            List<MonthlyCostHistoryDTO> costHistory = dashboardService.getCostHistoryByAccountId(accountId);
            return ResponseEntity.ok(costHistory);
        } catch (Exception e) {
            log.error("Error fetching cost history for account {}", accountId, e);
            return ResponseEntity.status(500).body(null);
        }
    }

    /**
     * Get all AI-generated cost optimization recommendations for an account.
     * Ordered by priority (HIGH → MEDIUM → LOW).
     * 
     * @param accountId the AWS account ID
     * @return List of AiRecommendationDTO
     */
    @GetMapping("/recommendations/{accountId}")
    public ResponseEntity<List<AiRecommendationDTO>> getRecommendations(@PathVariable Long accountId) {
        log.info("Fetching recommendations for account: {}", accountId);
        try {
            List<AiRecommendationDTO> recommendations = dashboardService.getRecommendationsByAccountId(accountId);
            return ResponseEntity.ok(recommendations);
        } catch (Exception e) {
            log.error("Error fetching recommendations for account {}", accountId, e);
            return ResponseEntity.status(500).body(null);
        }
    }

    /**
     * Get all active budget alerts for an account.
     * Includes budget exceeded, anomalies, and forecast warnings.
     * 
     * @param accountId the AWS account ID
     * @return List of BudgetAlertDTO with ACTIVE status
     */
    @GetMapping("/alerts/{accountId}")
    public ResponseEntity<List<BudgetAlertDTO>> getAlerts(@PathVariable Long accountId) {
        log.info("Fetching alerts for account: {}", accountId);
        try {
            List<BudgetAlertDTO> alerts = dashboardService.getAlertsByAccountId(accountId);
            return ResponseEntity.ok(alerts);
        } catch (Exception e) {
            log.error("Error fetching alerts for account {}", accountId, e);
            return ResponseEntity.status(500).body(null);
        }
    }
}
