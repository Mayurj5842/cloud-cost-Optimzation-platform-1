package com.cloudcostai.repository;

import com.cloudcostai.entity.AiRecommendation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for AiRecommendation entity.
 * Provides queries for cost optimization recommendations.
 */
@Repository
public interface AiRecommendationRepository extends JpaRepository<AiRecommendation, Long> {
    /**
     * Find all recommendations for a specific AWS account, ordered by priority
     */
    @Query("SELECT r FROM AiRecommendation r WHERE r.awsAccount.id = :accountId ORDER BY FIELD(r.priority, 'HIGH', 'MEDIUM', 'LOW')")
    List<AiRecommendation> findByAccountIdOrderByPriority(@Param("accountId") Long accountId);

    /**
     * Find all pending recommendations for an account
     */
    @Query("SELECT r FROM AiRecommendation r WHERE r.awsAccount.id = :accountId AND r.status = 'PENDING' ORDER BY r.priority DESC")
    List<AiRecommendation> findPendingByAccountId(@Param("accountId") Long accountId);

    /**
     * Count total recommendations for seeding check
     */
    long countByAwsAccountId(Long accountId);
}
