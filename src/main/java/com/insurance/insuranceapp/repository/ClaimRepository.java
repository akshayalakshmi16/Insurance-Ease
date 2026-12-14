package com.insurance.insuranceapp.repository;

import com.insurance.insuranceapp.model.Claim;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ClaimRepository extends JpaRepository<Claim, Long> {
    List<Claim> findByReasonContainingIgnoreCase(String reason);
    List<Claim> findByStatusIgnoreCase(String status);
    long countByStatusIgnoreCase(String status);

    List<Claim> findByUserId(Long userId);
    java.util.Optional<Claim> findByClaimIdAndUserId(Long claimId, Long userId);
    List<Claim> findByUserIdAndReasonContainingIgnoreCase(Long userId, String reason);
    List<Claim> findByUserIdAndStatusIgnoreCase(Long userId, String status);
    long countByUserId(Long userId);
    long countByUserIdAndStatusIgnoreCase(Long userId, String status);
}
