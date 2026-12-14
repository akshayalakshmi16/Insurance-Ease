package com.insurance.insuranceapp.service;

import com.insurance.insuranceapp.dto.DashboardStats;
import com.insurance.insuranceapp.exception.BadRequestException;
import com.insurance.insuranceapp.exception.ResourceNotFoundException;
import com.insurance.insuranceapp.model.Claim;
import com.insurance.insuranceapp.repository.ClaimRepository;
import com.insurance.insuranceapp.repository.PolicyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class ClaimService {

    private final ClaimRepository claimRepository;
    private final PolicyRepository policyRepository;

    @Autowired
    public ClaimService(ClaimRepository claimRepository, PolicyRepository policyRepository) {
        this.claimRepository = claimRepository;
        this.policyRepository = policyRepository;
    }

    public Claim createClaim(Claim claim, Long userId) {
        if (claim.getClaimAmount() == null || claim.getClaimAmount() <= 0) {
            throw new BadRequestException("Claim amount must be a positive amount");
        }
        if (claim.getReason() == null || claim.getReason().trim().isEmpty()) {
            throw new BadRequestException("Claim reason is required");
        }
        if (claim.getStatus() == null || claim.getStatus().trim().isEmpty()) {
            claim.setStatus("Pending");
        }
        if (claim.getClaimDate() == null) {
            claim.setClaimDate(LocalDate.now());
        }
        claim.setUserId(userId);
        return claimRepository.save(claim);
    }

    @Transactional(readOnly = true)
    public List<Claim> getUserClaims(Long userId, String search, String status) {
        if (search != null && !search.trim().isEmpty()) {
            return claimRepository.findByUserIdAndReasonContainingIgnoreCase(userId, search.trim());
        }
        if (status != null && !status.trim().isEmpty() && !status.equalsIgnoreCase("ALL")) {
            return claimRepository.findByUserIdAndStatusIgnoreCase(userId, status.trim());
        }
        return claimRepository.findByUserId(userId);
    }

    @Transactional(readOnly = true)
    public Claim getUserClaimById(Long id, Long userId) {
        return claimRepository.findByClaimIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Claim not found with id: " + id));
    }

    public Claim updateUserClaim(Long id, Claim updatedClaim, Long userId) {
        Claim existing = getUserClaimById(id, userId);

        if (updatedClaim.getClaimAmount() != null && updatedClaim.getClaimAmount() <= 0) {
            throw new BadRequestException("Claim amount must be a positive amount");
        }

        existing.setReason(updatedClaim.getReason().trim());
        existing.setClaimAmount(updatedClaim.getClaimAmount());

        if (updatedClaim.getStatus() != null && !updatedClaim.getStatus().trim().isEmpty()) {
            existing.setStatus(updatedClaim.getStatus().trim());
        }
        if (updatedClaim.getPolicyNumber() != null) {
            existing.setPolicyNumber(updatedClaim.getPolicyNumber());
        }
        if (updatedClaim.getClaimDate() != null) {
            existing.setClaimDate(updatedClaim.getClaimDate());
        }

        return claimRepository.save(existing);
    }

    public void deleteUserClaim(Long id, Long userId) {
        Claim existing = getUserClaimById(id, userId);
        claimRepository.delete(existing);
    }

    @Transactional(readOnly = true)
    public DashboardStats getUserDashboardStats(Long userId) {
        long totalPolicies = policyRepository.findByUserId(userId).size();
        long totalClaims = claimRepository.countByUserId(userId);
        long pending = claimRepository.countByUserIdAndStatusIgnoreCase(userId, "Pending");
        long approved = claimRepository.countByUserIdAndStatusIgnoreCase(userId, "Approved");
        long rejected = claimRepository.countByUserIdAndStatusIgnoreCase(userId, "Rejected");

        return new DashboardStats(totalPolicies, totalClaims, pending, approved, rejected);
    }

    public Claim createClaim(Claim claim) {
        return createClaim(claim, claim.getUserId());
    }

    @Transactional(readOnly = true)
    public List<Claim> getAllClaims() {
        return claimRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Claim getClaimById(Long id) {
        return claimRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Claim not found with id: " + id));
    }

    public Claim updateClaim(Long id, Claim updatedClaim) {
        return updateUserClaim(id, updatedClaim, updatedClaim.getUserId());
    }

    public void deleteClaim(Long id) {
        Claim existing = getClaimById(id);
        claimRepository.delete(existing);
    }

    @Transactional(readOnly = true)
    public List<Claim> searchClaims(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return claimRepository.findAll();
        }
        return claimRepository.findByReasonContainingIgnoreCase(keyword.trim());
    }

    @Transactional(readOnly = true)
    public List<Claim> filterByStatus(String status) {
        if (status == null || status.trim().isEmpty() || status.equalsIgnoreCase("ALL")) {
            return claimRepository.findAll();
        }
        return claimRepository.findByStatusIgnoreCase(status.trim());
    }

    @Transactional(readOnly = true)
    public DashboardStats getDashboardStats() {
        long totalPolicies = policyRepository.count();
        long totalClaims = claimRepository.count();
        long pending = claimRepository.countByStatusIgnoreCase("Pending");
        long approved = claimRepository.countByStatusIgnoreCase("Approved");
        long rejected = claimRepository.countByStatusIgnoreCase("Rejected");

        return new DashboardStats(totalPolicies, totalClaims, pending, approved, rejected);
    }
}
