package com.cloudcostai.repository;

import com.cloudcostai.entity.CloudService;
import com.cloudcostai.entity.AwsAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for CloudService entity.
 * Provides CRUD and queries for cloud services associated with AWS accounts.
 */
@Repository
public interface CloudServiceRepository extends JpaRepository<CloudService, Long> {
    List<CloudService> findByAwsAccount(AwsAccount awsAccount);
    List<CloudService> findByAwsAccountId(Long accountId);
}
