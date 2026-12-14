package com.example.data

enum class PolicyType(val displayName: String, val iconEmoji: String) {
    HEALTH("Health Care", "🏥"),
    AUTO("Comprehensive Auto", "🚗"),
    LIFE("Term Life", "🛡️"),
    HOME("Homeowners Property", "🏡")
}

enum class PolicyStatus(val displayName: String) {
    ACTIVE("Active"),
    EXPIRED("Expired"),
    PENDING("Pending")
}

enum class ClaimStatus(val displayName: String) {
    PENDING("Pending Review"),
    APPROVED("Approved"),
    REJECTED("Rejected")
}

data class User(
    val id: Long = 1L,
    val name: String = "Akshaya Lakshmi S",
    val email: String = "akshaya162k@gmail.com",
    val phone: String = "(555) 382-9910",
    val address: String = "742 Evergreen Terrace, Springfield, OR",
    val memberSince: String = "January 2023",
    val policyHolderId: String = "APX-88219"
)

data class Policy(
    val id: Long,
    val policyNumber: String,
    val name: String,
    val type: PolicyType,
    val premium: Double,
    val coverageAmount: Double,
    val startDate: String,
    val expiryDate: String,
    val status: PolicyStatus,
    val deductible: Double = 500.0,
    val description: String = ""
)

data class Claim(
    val id: Long,
    val claimNumber: String,
    val policyId: Long,
    val policyName: String,
    val amount: Double,
    val filedDate: String,
    val incidentDate: String,
    val reason: String,
    val status: ClaimStatus,
    val notes: String = ""
)

data class AppNotification(
    val id: Long,
    val title: String,
    val message: String,
    val timestamp: String,
    val isRead: Boolean = false
)

data class UserSettings(
    val claimAlertsEnabled: Boolean = true,
    val renewalRemindersEnabled: Boolean = true,
    val paperlessBillingEnabled: Boolean = true
)
