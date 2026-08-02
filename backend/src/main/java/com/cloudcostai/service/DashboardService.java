package com.cloudcostai.service;

import com.cloudcostai.dto.*;
import com.cloudcostai.entity.*;
import com.cloudcostai.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service layer for dashboard operations.
 * Aggregates data from multiple repositories and transforms entities to DTOs.
 * Acts as a bridge between controllers and data access layers.
 * 
 * To optimize with real AWS data:
 * 1. Inject AWS SDK clients (Cost Explorer, EC2, RDS, etc.)
 * 2. Replace repository queries with AWS API calls
 * 3. Keep the same method signatures and DTO transformations (minimal frontend changes)
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardService {

    private final AwsAccountRepository awsAccountRepository;
    private final CloudServiceRepository cloudServiceRepository;
    private final MonthlyCostHistoryRepository monthlyCostHistoryRepository;
    private final AiRecommendationRepository aiRecommendationRepository;
    private final BudgetAlertRepository budgetAlertRepository;

    /**
     * Fetches complete dashboard summary for the first AWS account.
     * In a multi-account scenario, this would accept accountId as parameter.
     * 
     * @return DashboardSummaryDTO containing all dashboard data
     */
    public DashboardSummaryDTO getDashboardSummary() {
        // Fetch the first account (or implement multi-account logic)
        AwsAccount account = awsAccountRepository.findAll().stream()
                .findFirst()
                .orElseThrow(() -> new RuntimeException("No AWS account found. Please connect an account first."));

        return getDashboardSummaryByAccountId(account.getId());
    }

    /**
     * Fetches complete dashboard summary for a specific AWS account.
     * 
     * @param accountId the AWS account ID
     * @return DashboardSummaryDTO containing all dashboard data
     */
    public DashboardSummaryDTO getDashboardSummaryByAccountId(Long accountId) {
        log.debug("Fetching dashboard summary for account ID: {}", accountId);

        AwsAccount account = awsAccountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found with ID: " + accountId));

        List<CloudService> services = cloudServiceRepository.findByAwsAccountId(accountId);
        List<MonthlyCostHistory> costHistory = monthlyCostHistoryRepository.findByAccountIdOrderByMonthDesc(accountId);
        List<AiRecommendation> recommendations = aiRecommendationRepository.findByAccountIdOrderByPriority(accountId);
        List<BudgetAlert> alerts = budgetAlertRepository.findActiveAlertsByAccountId(accountId);

        // Calculate metrics
        BigDecimal monthlySpend = calculateMonthlySpend(services);
        BigDecimal dailySpend = monthlySpend.divide(BigDecimal.valueOf(30), 2, java.math.RoundingMode.HALF_UP);
        BigDecimal monthlySavings = calculateMonthlySavings(recommendations);
        Integer anomalyCount = budgetAlertRepository.findActiveAlertsByAccountId(accountId).stream()
                .filter(a -> a.getAlertType() == BudgetAlert.AlertType.ANOMALY_DETECTED)
                .toList()
                .size();

        // Transform to DTOs
        List<CloudServiceDTO> servicesDTOs = services.stream()
                .map(this::toCloudServiceDTO)
                .collect(Collectors.toList());

        List<MonthlyCostHistoryDTO> costHistoryDTOs = costHistory.stream()
                .map(this::toMonthlyCostHistoryDTO)
                .collect(Collectors.toList());

        List<AiRecommendationDTO> recommendationsDTOs = recommendations.stream()
                .map(this::toAiRecommendationDTO)
                .collect(Collectors.toList());

        List<BudgetAlertDTO> alertsDTOs = alerts.stream()
                .map(this::toBudgetAlertDTO)
                .collect(Collectors.toList());

        return DashboardSummaryDTO.builder()
                .accountId(account.getId())
                .accountName(account.getAccountName())
                .accountNumber(account.getAccountId())
                .region(account.getRegion())
                .provider(account.getProvider())
                .status(account.getStatus().toString())
                .monthlySpend(monthlySpend)
                .dailySpend(dailySpend)
                .monthlySavings(monthlySavings)
                .anomalyCount(anomalyCount)
                .services(servicesDTOs)
                .costHistory(costHistoryDTOs)
                .recommendations(recommendationsDTOs)
                .alerts(alertsDTOs)
                .build();
    }

    /**
     * Fetches all cloud services for an account.
     */
    public List<CloudServiceDTO> getServicesByAccountId(Long accountId) {
        return cloudServiceRepository.findByAwsAccountId(accountId).stream()
                .map(this::toCloudServiceDTO)
                .collect(Collectors.toList());
    }

    /**
     * Fetches monthly cost history for an account.
     */
    public List<MonthlyCostHistoryDTO> getCostHistoryByAccountId(Long accountId) {
        return monthlyCostHistoryRepository.findByAccountIdOrderByMonthDesc(accountId).stream()
                .map(this::toMonthlyCostHistoryDTO)
                .collect(Collectors.toList());
    }

    /**
     * Fetches all recommendations for an account.
     */
    public List<AiRecommendationDTO> getRecommendationsByAccountId(Long accountId) {
        return aiRecommendationRepository.findByAccountIdOrderByPriority(accountId).stream()
                .map(this::toAiRecommendationDTO)
                .collect(Collectors.toList());
    }

    /**
     * Fetches all active budget alerts for an account.
     */
    public List<BudgetAlertDTO> getAlertsByAccountId(Long accountId) {
        return budgetAlertRepository.findActiveAlertsByAccountId(accountId).stream()
                .map(this::toBudgetAlertDTO)
                .collect(Collectors.toList());
    }

    // ============ DTO Conversion Methods ============

    private CloudServiceDTO toCloudServiceDTO(CloudService service) {
        return CloudServiceDTO.builder()
                .id(service.getId())
                .serviceName(service.getServiceName())
                .resourceCount(service.getResourceCount())
                .monthlyCost(service.getMonthlyCost())
                .dailyCost(service.getDailyCost())
                .status(service.getStatus().toString())
                .createdAt(service.getCreatedAt())
                .updatedAt(service.getUpdatedAt())
                .build();
    }

    private MonthlyCostHistoryDTO toMonthlyCostHistoryDTO(MonthlyCostHistory history) {
        return MonthlyCostHistoryDTO.builder()
                .id(history.getId())
                .month(history.getMonth())
                .totalCost(history.getTotalCost())
                .build();
    }

    private AiRecommendationDTO toAiRecommendationDTO(AiRecommendation recommendation) {
        return AiRecommendationDTO.builder()
                .id(recommendation.getId())
                .title(recommendation.getTitle())
                .description(recommendation.getDescription())
                .priority(recommendation.getPriority().toString())
                .estimatedMonthlySavings(recommendation.getEstimatedMonthlySavings())
                .status(recommendation.getStatus().toString())
                .createdAt(recommendation.getCreatedAt())
                .updatedAt(recommendation.getUpdatedAt())
                .build();
    }

    private BudgetAlertDTO toBudgetAlertDTO(BudgetAlert alert) {
        return BudgetAlertDTO.builder()
                .id(alert.getId())
                .alertTitle(alert.getAlertTitle())
                .alertType(alert.getAlertType().toString())
                .currentSpending(alert.getCurrentSpending())
                .budgetLimit(alert.getBudgetLimit())
                .status(alert.getStatus().toString())
                .createdAt(alert.getCreatedAt())
                .updatedAt(alert.getUpdatedAt())
                .build();
    }

    // ============ Helper Methods ============

    /**
     * Calculates total monthly spend from all services.
     */
    private BigDecimal calculateMonthlySpend(List<CloudService> services) {
        return services.stream()
                .map(CloudService::getMonthlyCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Calculates total monthly savings from all pending recommendations.
     */
    private BigDecimal calculateMonthlySavings(List<AiRecommendation> recommendations) {
        return recommendations.stream()
                .filter(r -> r.getStatus() == AiRecommendation.RecommendationStatus.PENDING)
                .map(AiRecommendation::getEstimatedMonthlySavings)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
