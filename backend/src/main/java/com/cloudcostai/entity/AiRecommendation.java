package com.cloudcostai.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.Instant;

/**
 * JPA Entity representing an AI-generated cost optimization recommendation.
 * Mock recommendations are seeded to demonstrate recommendations dashboard.
 * Can be extended with real AI/ML recommendations or AWS Trusted Advisor integration.
 */
@Entity
@Table(name = "ai_recommendations")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AiRecommendation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "aws_account_id", nullable = false)
    private AwsAccount awsAccount;

    @Column(nullable = false)
    private String title; // e.g., "Downsize EC2 Instance Type"

    @Column(nullable = false, length = 500)
    private String description; // Detailed recommendation text

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Priority priority; // HIGH, MEDIUM, LOW

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal estimatedMonthlySavings; // Savings in USD

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private RecommendationStatus status; // PENDING, IMPLEMENTED, DISMISSED, EXPIRED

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

    public enum Priority {
        HIGH, MEDIUM, LOW
    }

    public enum RecommendationStatus {
        PENDING, IMPLEMENTED, DISMISSED, EXPIRED
    }
}
