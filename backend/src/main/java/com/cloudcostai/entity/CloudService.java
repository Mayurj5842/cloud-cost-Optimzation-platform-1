package com.cloudcostai.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.Instant;

/**
 * JPA Entity representing a Cloud Service (EC2, S3, RDS, Lambda, etc.).
 * Tracks active resources, costs, and status for each service within an AWS account.
 * Mock data can be replaced with real AWS API calls using Cost Explorer API.
 */
@Entity
@Table(name = "cloud_services")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CloudService {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "aws_account_id", nullable = false)
    private AwsAccount awsAccount;

    @Column(nullable = false)
    private String serviceName; // EC2, S3, RDS, Lambda, CloudWatch, ECS, VPC

    @Column(nullable = false)
    private Integer resourceCount; // Number of active resources

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal monthlyCost; // Cost in USD

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal dailyCost; // Extrapolated daily cost

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private ServiceStatus status; // ACTIVE, IDLE, DEPRECATED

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

    public enum ServiceStatus {
        ACTIVE, IDLE, DEPRECATED
    }
}
