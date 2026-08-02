package com.cloudcostai.dto;

import lombok.*;
import java.math.BigDecimal;
import java.util.List;

/**
 * DTO for Dashboard Summary responses.
 * Aggregates all dashboard data (account, services, costs, recommendations, alerts)
 * in a single response for efficient frontend rendering.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardSummaryDTO {
    private Long accountId;
    private String accountName;
    private String accountNumber;
    private String region;
    private String provider;
    private String status;

    // Current month cost metrics
    private BigDecimal monthlySpend;
    private BigDecimal dailySpend;
    private BigDecimal monthlySavings;
    private Integer anomalyCount;

    // Services breakdown
    private List<CloudServiceDTO> services;

    // Cost trend (last 12 months)
    private List<MonthlyCostHistoryDTO> costHistory;

    // Recommendations
    private List<AiRecommendationDTO> recommendations;

    // Active alerts
    private List<BudgetAlertDTO> alerts;
}
