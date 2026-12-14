package com.insurance.insuranceapp.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;

@Entity
@Table(name = "claim")
public class Claim {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "claim_id")
    private Long claimId;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "policy_number", length = 100)
    private String policyNumber = "POL-GENERAL";

    @NotBlank(message = "Claim reason is required")
    @Column(nullable = false, length = 255)
    private String reason;

    @NotNull(message = "Claim amount is required")
    @Positive(message = "Claim amount must be a positive number")
    @Column(name = "claim_amount", nullable = false)
    private Double claimAmount;

    @NotBlank(message = "Claim status is required")
    @Pattern(regexp = "^(Pending|Approved|Rejected)$", message = "Status must be Pending, Approved, or Rejected")
    @Column(nullable = false, length = 50)
    private String status = "Pending";

    @Column(name = "claim_date")
    private LocalDate claimDate;

    public Claim() {
    }

    public Claim(Long claimId, String policyNumber, String reason, Double claimAmount, String status, LocalDate claimDate) {
        this.claimId = claimId;
        this.policyNumber = policyNumber != null ? policyNumber : "POL-GENERAL";
        this.reason = reason;
        this.claimAmount = claimAmount;
        this.status = status != null ? status : "Pending";
        this.claimDate = claimDate != null ? claimDate : LocalDate.now();
    }

    public Long getClaimId() {
        return claimId;
    }

    public void setClaimId(Long claimId) {
        this.claimId = claimId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getPolicyNumber() {
        return policyNumber;
    }

    public void setPolicyNumber(String policyNumber) {
        this.policyNumber = policyNumber;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public Double getClaimAmount() {
        return claimAmount;
    }

    public void setClaimAmount(Double claimAmount) {
        this.claimAmount = claimAmount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDate getClaimDate() {
        return claimDate;
    }

    public void setClaimDate(LocalDate claimDate) {
        this.claimDate = claimDate;
    }

    @Override
    public String toString() {
        return "Claim{" +
                "claimId=" + claimId +
                ", policyNumber='" + policyNumber + '\'' +
                ", reason='" + reason + '\'' +
                ", claimAmount=" + claimAmount +
                ", status='" + status + '\'' +
                ", claimDate=" + claimDate +
                '}';
    }
}
