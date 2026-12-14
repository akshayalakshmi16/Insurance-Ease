package com.insurance.insuranceapp.repository;

import com.insurance.insuranceapp.model.Policy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PolicyRepository extends JpaRepository<Policy, Long> {
    List<Policy> findByPolicyNameContainingIgnoreCase(String policyName);
    List<Policy> findByUserId(Long userId);
    List<Policy> findByUserIdAndPolicyNameContainingIgnoreCase(Long userId, String policyName);
    java.util.Optional<Policy> findByPolicyIdAndUserId(Long policyId, Long userId);
}
