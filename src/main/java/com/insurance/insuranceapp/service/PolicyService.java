package com.insurance.insuranceapp.service;

import com.insurance.insuranceapp.exception.BadRequestException;
import com.insurance.insuranceapp.exception.ResourceNotFoundException;
import com.insurance.insuranceapp.model.Policy;
import com.insurance.insuranceapp.repository.PolicyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class PolicyService {

    private final PolicyRepository policyRepository;

    @Autowired
    public PolicyService(PolicyRepository policyRepository) {
        this.policyRepository = policyRepository;
    }

    public Policy createPolicy(Policy policy, Long userId) {
        if (policy.getPremium() == null || policy.getPremium() <= 0) {
            throw new BadRequestException("Premium must be a positive amount");
        }
        if (policy.getCoverageAmount() == null || policy.getCoverageAmount() <= 0) {
            throw new BadRequestException("Coverage amount must be a positive amount");
        }
        if (policy.getPolicyName() == null || policy.getPolicyName().trim().isEmpty()) {
            throw new BadRequestException("Policy name is required");
        }
        policy.setUserId(userId);
        return policyRepository.save(policy);
    }

    @Transactional(readOnly = true)
    public List<Policy> getUserPolicies(Long userId, String search) {
        if (search != null && !search.trim().isEmpty()) {
            return policyRepository.findByUserIdAndPolicyNameContainingIgnoreCase(userId, search.trim());
        }
        return policyRepository.findByUserId(userId);
    }

    @Transactional(readOnly = true)
    public Policy getUserPolicyById(Long id, Long userId) {
        return policyRepository.findByPolicyIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Policy not found with id: " + id));
    }

    public Policy updateUserPolicy(Long id, Policy updatedPolicy, Long userId) {
        Policy existingPolicy = getUserPolicyById(id, userId);

        if (updatedPolicy.getPremium() != null && updatedPolicy.getPremium() <= 0) {
            throw new BadRequestException("Premium must be a positive amount");
        }
        if (updatedPolicy.getCoverageAmount() != null && updatedPolicy.getCoverageAmount() <= 0) {
            throw new BadRequestException("Coverage amount must be a positive amount");
        }

        existingPolicy.setPolicyName(updatedPolicy.getPolicyName().trim());
        existingPolicy.setPremium(updatedPolicy.getPremium());
        existingPolicy.setCoverageAmount(updatedPolicy.getCoverageAmount());
        existingPolicy.setDuration(updatedPolicy.getDuration());

        if (updatedPolicy.getPolicyType() != null) {
            existingPolicy.setPolicyType(updatedPolicy.getPolicyType());
        }
        if (updatedPolicy.getStartDate() != null) {
            existingPolicy.setStartDate(updatedPolicy.getStartDate());
        }
        if (updatedPolicy.getEndDate() != null) {
            existingPolicy.setEndDate(updatedPolicy.getEndDate());
        }

        return policyRepository.save(existingPolicy);
    }

    public void deleteUserPolicy(Long id, Long userId) {
        Policy existing = getUserPolicyById(id, userId);
        policyRepository.delete(existing);
    }

    @Transactional(readOnly = true)
    public List<Policy> getAllPolicies() {
        return policyRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Policy getPolicyById(Long id) {
        return policyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Policy not found with id: " + id));
    }

    public Policy updatePolicy(Long id, Policy updatedPolicy) {
        return updateUserPolicy(id, updatedPolicy, updatedPolicy.getUserId());
    }

    public void deletePolicy(Long id) {
        Policy existing = getPolicyById(id);
        policyRepository.delete(existing);
    }

    @Transactional(readOnly = true)
    public List<Policy> searchPolicies(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return policyRepository.findAll();
        }
        return policyRepository.findByPolicyNameContainingIgnoreCase(keyword.trim());
    }
}
