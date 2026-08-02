package com.cloudcostai.repository;

import com.cloudcostai.entity.AwsAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for AwsAccount entity.
 * Provides CRUD and custom query operations on AWS account data.
 */
@Repository
public interface AwsAccountRepository extends JpaRepository<AwsAccount, Long> {
    Optional<AwsAccount> findByAccountId(String accountId);
    boolean existsByAccountId(String accountId);
}
