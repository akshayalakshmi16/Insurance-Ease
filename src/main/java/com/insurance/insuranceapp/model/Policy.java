package com.insurance.insuranceapp.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;

@Entity
@Table(name = "policy")
public class Policy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "policy_id")
    private Long policyId;

    @Column(name = "user_id")
    private Long userId;

    @NotBlank(message = "Policy name is required")
    @Column(name = "policy_name", nullable = false, length = 150)
    private String policyName;

    @Column(name = "policy_type", length = 100)
    private String policyType = "General";

    @NotNull(message = "Premium amount is required")
    @Positive(message = "Premium must be a positive number")
    @Column(nullable = false)
    private Double premium;

    @NotNull(message = "Coverage amount is required")
    @Positive(message = "Coverage amount must be a positive number")
    @Column(name = "coverage_amount", nullable = false)
    private Double coverageAmount;

    @NotBlank(message = "Duration is required")
    @Column(nullable = false, length = 50)
    private String duration;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    public Policy() {
    }

    public Policy(Long policyId, String policyName, String policyType, Double premium, Double coverageAmount, String duration, LocalDate startDate, LocalDate endDate) {
        this.policyId = policyId;
        this.policyName = policyName;
        this.policyType = policyType != null ? policyType : "General";
        this.premium = premium;
        this.coverageAmount = coverageAmount;
        this.duration = duration;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public Long getPolicyId() {
        return policyId;
    }

    public void setPolicyId(Long policyId) {
        this.policyId = policyId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getPolicyName() {
        return policyName;
    }

    public void setPolicyName(String policyName) {
        this.policyName = policyName;
    }

    public String getPolicyType() {
        return policyType;
    }

    public void setPolicyType(String policyType) {
        this.policyType = policyType;
    }

    public Double getPremium() {
        return premium;
    }

    public void setPremium(Double premium) {
        this.premium = premium;
    }

    public Double getCoverageAmount() {
        return coverageAmount;
    }

    public void setCoverageAmount(Double coverageAmount) {
        this.coverageAmount = coverageAmount;
    }

    public String getDuration() {
        return duration;
    }

    public void setDuration(String duration) {
        this.duration = duration;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    @Override
    public String toString() {
        return "Policy{" +
                "policyId=" + policyId +
                ", policyName='" + policyName + '\'' +
                ", policyType='" + policyType + '\'' +
                ", premium=" + premium +
                ", coverageAmount=" + coverageAmount +
                ", duration='" + duration + '\'' +
                '}';
    }
}
