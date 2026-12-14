package com.insurance.insuranceapp.repository;

import com.insurance.insuranceapp.model.User;
import com.insurance.insuranceapp.model.VerificationToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface VerificationTokenRepository extends JpaRepository<VerificationToken, Long> {
    Optional<VerificationToken> findByToken(String token);
    Optional<VerificationToken> findTopByUserOrderByCreatedAtDesc(User user);
    void deleteByUser(User user);
}
