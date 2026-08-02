package com.cloudcostai.repository;

import com.cloudcostai.entity.BudgetAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for BudgetAlert entity.
 * Provides queries for budget tracking and alert management.
 */
@Repository
public interface BudgetAlertRepository extends JpaRepository<BudgetAlert, Long> {
    /**
     * Find all active alerts for a specific AWS account
     */
    @Query("SELECT a FROM BudgetAlert a WHERE a.awsAccount.id = :accountId AND a.status = 'ACTIVE'")
    List<BudgetAlert> findActiveAlertsByAccountId(@Param("accountId") Long accountId);

    /**
     * Find all alerts for an account, ordered by creation date descending
     */
    @Query("SELECT a FROM BudgetAlert a WHERE a.awsAccount.id = :accountId ORDER BY a.createdAt DESC")
    List<BudgetAlert> findByAccountIdOrderByCreatedAtDesc(@Param("accountId") Long accountId);

    /**
     * Count total alerts for seeding check
     */
    long countByAwsAccountId(Long accountId);
}
