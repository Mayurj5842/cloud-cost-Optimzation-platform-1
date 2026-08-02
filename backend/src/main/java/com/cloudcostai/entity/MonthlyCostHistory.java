package com.cloudcostai.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.Instant;

/**
 * JPA Entity representing monthly cost history.
 * Stores aggregated costs for each month over the last 12 months.
 * Mock data can be replaced with real AWS Cost Explorer API data.
 */
@Entity
@Table(name = "monthly_cost_history")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(exclude = "awsAccount")
public class MonthlyCostHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "aws_account_id", nullable = false)
    private AwsAccount awsAccount;

    @Column(nullable = false)
    private YearMonth month; // e.g., 2023-12, 2024-01, etc.

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalCost; // Total cost in USD for the month

    @Column(updatable = false)
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }
}
