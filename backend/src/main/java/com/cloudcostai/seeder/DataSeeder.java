package com.cloudcostai.seeder;

import com.cloudcostai.entity.*;
import com.cloudcostai.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.*;

/**
 * DataSeeder is responsible for inserting mock data into the database on application startup.
 * It only inserts data if the database is empty (checking if AWS account exists).
 * This allows for clean development and demo purposes.
 * 
 * To replace this with real AWS SDK:
 * 1. Remove or disable this component
 * 2. Create scheduled tasks or event listeners that fetch real data from AWS APIs
 * 3. Use the same entity/repository structure (no frontend changes needed)
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final AwsAccountRepository awsAccountRepository;
    private final CloudServiceRepository cloudServiceRepository;
    private final MonthlyCostHistoryRepository monthlyCostHistoryRepository;
    private final AiRecommendationRepository aiRecommendationRepository;
    private final BudgetAlertRepository budgetAlertRepository;

    @Override
    public void run(String... args) throws Exception {
        // Only seed if database is empty
        if (awsAccountRepository.count() == 0) {
            log.info("Database is empty. Seeding mock cloud cost data...");
            seedMockData();
            log.info("Mock data seeding completed successfully.");
        } else {
            log.info("Database already contains data. Skipping mock data seeding.");
        }
    }

    private void seedMockData() {
        // 1. Create AWS Account
        AwsAccount account = createAwsAccount();

        // 2. Create Cloud Services
        createCloudServices(account);

        // 3. Create Monthly Cost History (last 12 months)
        createMonthlyCostHistory(account);

        // 4. Create AI Recommendations
        createAiRecommendations(account);

        // 5. Create Budget Alerts
        createBudgetAlerts(account);
    }

    private AwsAccount createAwsAccount() {
        AwsAccount account = AwsAccount.builder()
                .accountId("123456789012")
                .accountName("Production AWS Account")
                .region("us-east-1")
                .provider("AWS")
                .status(AwsAccount.AccountStatus.ACTIVE)
                .build();

        return awsAccountRepository.save(account);
    }

    private void createCloudServices(AwsAccount account) {
        List<CloudService> services = Arrays.asList(
                CloudService.builder()
                        .awsAccount(account)
                        .serviceName("EC2")
                        .resourceCount(24)
                        .monthlyCost(new BigDecimal("3245.60"))
                        .dailyCost(new BigDecimal("108.19"))
                        .status(CloudService.ServiceStatus.ACTIVE)
                        .build(),
                CloudService.builder()
                        .awsAccount(account)
                        .serviceName("S3")
                        .resourceCount(156)
                        .monthlyCost(new BigDecimal("2150.80"))
                        .dailyCost(new BigDecimal("71.69"))
                        .status(CloudService.ServiceStatus.ACTIVE)
                        .build(),
                CloudService.builder()
                        .awsAccount(account)
                        .serviceName("RDS")
                        .resourceCount(8)
                        .monthlyCost(new BigDecimal("1890.45"))
                        .dailyCost(new BigDecimal("63.02"))
                        .status(CloudService.ServiceStatus.ACTIVE)
                        .build(),
                CloudService.builder()
                        .awsAccount(account)
                        .serviceName("Lambda")
                        .resourceCount(42)
                        .monthlyCost(new BigDecimal("450.30"))
                        .dailyCost(new BigDecimal("15.01"))
                        .status(CloudService.ServiceStatus.ACTIVE)
                        .build(),
                CloudService.builder()
                        .awsAccount(account)
                        .serviceName("CloudWatch")
                        .resourceCount(15)
                        .monthlyCost(new BigDecimal("320.75"))
                        .dailyCost(new BigDecimal("10.69"))
                        .status(CloudService.ServiceStatus.ACTIVE)
                        .build(),
                CloudService.builder()
                        .awsAccount(account)
                        .serviceName("ECS")
                        .resourceCount(12)
                        .monthlyCost(new BigDecimal("1230.50"))
                        .dailyCost(new BigDecimal("41.02"))
                        .status(CloudService.ServiceStatus.ACTIVE)
                        .build(),
                CloudService.builder()
                        .awsAccount(account)
                        .serviceName("VPC")
                        .resourceCount(5)
                        .monthlyCost(new BigDecimal("180.20"))
                        .dailyCost(new BigDecimal("6.01"))
                        .status(CloudService.ServiceStatus.ACTIVE)
                        .build()
        );

        cloudServiceRepository.saveAll(services);
        log.info("Seeded {} cloud services", services.size());
    }

    private void createMonthlyCostHistory(AwsAccount account) {
        List<MonthlyCostHistory> costHistory = new ArrayList<>();
        YearMonth currentMonth = YearMonth.now();

        // Generate last 12 months of cost history with realistic trend
        BigDecimal[] costs = {
                new BigDecimal("8920.35"),   // 12 months ago
                new BigDecimal("9150.60"),
                new BigDecimal("9320.45"),
                new BigDecimal("9580.75"),
                new BigDecimal("10120.30"),
                new BigDecimal("10450.80"),
                new BigDecimal("10680.50"),
                new BigDecimal("10920.25"),
                new BigDecimal("11340.60"),
                new BigDecimal("11890.85"),
                new BigDecimal("12450.40"),
                new BigDecimal("12670.90")    // Current month
        };

        for (int i = 11; i >= 0; i--) {
            YearMonth month = currentMonth.minusMonths(i);
            costHistory.add(
                    MonthlyCostHistory.builder()
                            .awsAccount(account)
                            .month(month)
                            .totalCost(costs[11 - i])
                            .build()
            );
        }

        monthlyCostHistoryRepository.saveAll(costHistory);
        log.info("Seeded {} months of cost history", costHistory.size());
    }

    private void createAiRecommendations(AwsAccount account) {
        List<AiRecommendation> recommendations = Arrays.asList(
                AiRecommendation.builder()
                        .awsAccount(account)
                        .title("Downsize EC2 Instance Types")
                        .description("Several EC2 instances are consistently underutilized (CPU < 20%). Consider downsizing t3.xlarge to t3.large to reduce costs by approximately 50% per instance.")
                        .priority(AiRecommendation.Priority.HIGH)
                        .estimatedMonthlySavings(new BigDecimal("650.80"))
                        .status(AiRecommendation.RecommendationStatus.PENDING)
                        .build(),
                AiRecommendation.builder()
                        .awsAccount(account)
                        .title("Enable S3 Intelligent-Tiering")
                        .description("Automatically move objects between access tiers based on usage patterns. This can save 20-30% on storage costs for data with varied access patterns.")
                        .priority(AiRecommendation.Priority.HIGH)
                        .estimatedMonthlySavings(new BigDecimal("450.25"))
                        .status(AiRecommendation.RecommendationStatus.PENDING)
                        .build(),
                AiRecommendation.builder()
                        .awsAccount(account)
                        .title("Purchase RDS Reserved Instances")
                        .description("Your RDS usage is consistent. Purchasing 1-year reserved instances can save 30-50% compared to on-demand pricing.")
                        .priority(AiRecommendation.Priority.HIGH)
                        .estimatedMonthlySavings(new BigDecimal("756.18"))
                        .status(AiRecommendation.RecommendationStatus.PENDING)
                        .build(),
                AiRecommendation.builder()
                        .awsAccount(account)
                        .title("Delete Unattached EBS Volumes")
                        .description("Found 12 unattached EBS volumes consuming $85/month. These can be safely deleted if not needed for backup or recovery.")
                        .priority(AiRecommendation.Priority.MEDIUM)
                        .estimatedMonthlySavings(new BigDecimal("85.00"))
                        .status(AiRecommendation.RecommendationStatus.PENDING)
                        .build(),
                AiRecommendation.builder()
                        .awsAccount(account)
                        .title("Implement CloudFront for S3 Distribution")
                        .description("Serve static content via CloudFront to reduce S3 bandwidth charges. Setup is quick and can reduce egress costs by 50-70%.")
                        .priority(AiRecommendation.Priority.MEDIUM)
                        .estimatedMonthlySavings(new BigDecimal("320.45"))
                        .status(AiRecommendation.RecommendationStatus.PENDING)
                        .build(),
                AiRecommendation.builder()
                        .awsAccount(account)
                        .title("Remove Idle Security Groups")
                        .description("Detected 23 security groups with no associated resources. Removing these won't affect costs but improves security posture.")
                        .priority(AiRecommendation.Priority.LOW)
                        .estimatedMonthlySavings(new BigDecimal("0.00"))
                        .status(AiRecommendation.RecommendationStatus.PENDING)
                        .build()
        );

        aiRecommendationRepository.saveAll(recommendations);
        log.info("Seeded {} AI recommendations", recommendations.size());
    }

    private void createBudgetAlerts(AwsAccount account) {
        List<BudgetAlert> alerts = Arrays.asList(
                BudgetAlert.builder()
                        .awsAccount(account)
                        .alertTitle("Monthly Budget Exceeded by 5%")
                        .alertType(BudgetAlert.AlertType.BUDGET_EXCEEDED)
                        .currentSpending(new BigDecimal("12670.90"))
                        .budgetLimit(new BigDecimal("12000.00"))
                        .status(BudgetAlert.AlertStatus.ACTIVE)
                        .build(),
                BudgetAlert.builder()
                        .awsAccount(account)
                        .alertTitle("Anomaly Detected: EC2 Spike")
                        .alertType(BudgetAlert.AlertType.ANOMALY_DETECTED)
                        .currentSpending(new BigDecimal("3450.60"))
                        .budgetLimit(new BigDecimal("3000.00"))
                        .status(BudgetAlert.AlertStatus.ACTIVE)
                        .build(),
                BudgetAlert.builder()
                        .awsAccount(account)
                        .alertTitle("Forecast: Will Exceed Budget in 5 Days")
                        .alertType(BudgetAlert.AlertType.FORECAST_WARNING)
                        .currentSpending(new BigDecimal("10200.00"))
                        .budgetLimit(new BigDecimal("12000.00"))
                        .status(BudgetAlert.AlertStatus.ACTIVE)
                        .build()
        );

        budgetAlertRepository.saveAll(alerts);
        log.info("Seeded {} budget alerts", alerts.size());
    }
}
