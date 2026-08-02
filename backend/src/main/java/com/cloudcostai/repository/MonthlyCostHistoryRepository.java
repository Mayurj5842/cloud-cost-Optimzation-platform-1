package com.cloudcostai.repository;

import com.cloudcostai.entity.MonthlyCostHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for MonthlyCostHistory entity.
 * Provides queries for cost trends and historical analysis.
 */
@Repository
public interface MonthlyCostHistoryRepository extends JpaRepository<MonthlyCostHistory, Long> {
    /**
     * Find all cost history records for a specific AWS account, ordered by month descending.
     * Typically used to fetch the last 12 months of cost data.
     */
    @Query("SELECT m FROM MonthlyCostHistory m WHERE m.awsAccount.id = :accountId ORDER BY m.month DESC")
    List<MonthlyCostHistory> findByAccountIdOrderByMonthDesc(@Param("accountId") Long accountId);

    /**
     * Count total records for an account to determine if seeding is needed
     */
    long countByAwsAccountId(Long accountId);
}
