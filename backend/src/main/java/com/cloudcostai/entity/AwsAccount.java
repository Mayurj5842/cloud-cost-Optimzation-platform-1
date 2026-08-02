package com.cloudcostai.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

/**
 * JPA Entity representing an AWS Account.
 * Stores account metadata and connection information.
 * Can be extended later to connect with real AWS APIs.
 */
@Entity
@Table(name = "aws_accounts")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AwsAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String accountId;

    @Column(nullable = false)
    private String accountName;

    @Column(nullable = false)
    private String region;

    @Column(nullable = false)
    private String provider; // AWS, Azure, GCP

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private AccountStatus status; // ACTIVE, INACTIVE, PENDING_VERIFICATION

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

    public enum AccountStatus {
        ACTIVE, INACTIVE, PENDING_VERIFICATION
    }
}
