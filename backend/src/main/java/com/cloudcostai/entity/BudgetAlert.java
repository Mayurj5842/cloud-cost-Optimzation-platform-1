package com.cloudcostai.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.Instant;

/**
 * JPA Entity representing a budget alert.
 * Tracks budget limits and alerts when actual spending exceeds thresholds.
 * Mock alerts demonstrate budget tracking and anomaly detection.
 */
@Entity
@Table(name = "budget_alerts")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BudgetAlert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "aws_account_id", nullable = false)
    private AwsAccount awsAccount;

    @Column(nullable = false)
    private String alertTitle; // e.g., "Monthly Budget Exceeded"

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private AlertType alertType; // BUDGET_EXCEEDED, ANOMALY_DETECTED, FORECAST_WARNING

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal currentSpending; // Current month's spending

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal budgetLimit; // Set budget limit

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private AlertStatus status; // ACTIVE, RESOLVED, DISMISSED

    @Column(updatable = false)
    private Instant createdAt;

    @Column
    private Instant updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
        updatedAt = Instant.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }

    public enum AlertType {
        BUDGET_EXCEEDED, ANOMALY_DETECTED, FORECAST_WARNING
    }

    public enum AlertStatus {
        ACTIVE, RESOLVED, DISMISSED
    }
}
