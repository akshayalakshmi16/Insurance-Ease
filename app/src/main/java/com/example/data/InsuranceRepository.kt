package com.example.data

import com.example.data.local.InsurancePolicyDao
import com.example.data.local.toDomainModel
import com.example.data.local.toEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class InsuranceRepository(
    private val policyDao: InsurancePolicyDao? = null,
    private val coroutineScope: CoroutineScope = CoroutineScope(Dispatchers.IO)
) {

    private val _currentUser = MutableStateFlow<User?>(
        User(
            id = 1L,
            name = "Akshaya Lakshmi S",
            email = "akshaya162k@gmail.com",
            phone = "(555) 382-9910",
            address = "742 Evergreen Terrace, Springfield, OR",
            memberSince = "January 2023",
            policyHolderId = "APX-88219"
        )
    )
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _policies = MutableStateFlow<List<Policy>>(
        listOf(
            Policy(
                id = 101L,
                policyNumber = "POL-HLTH-2024-01",
                name = "Apex Health Shield Comprehensive",
                type = PolicyType.HEALTH,
                premium = 280.0,
                coverageAmount = 500000.0,
                startDate = "2024-01-01",
                expiryDate = "2025-01-01",
                status = PolicyStatus.ACTIVE,
                deductible = 500.0,
                description = "Full in-network inpatient & outpatient coverage with prescription drug protection."
            ),
            Policy(
                id = 102L,
                policyNumber = "POL-AUTO-2023-88",
                name = "Apex DriveGuard Premium",
                type = PolicyType.AUTO,
                premium = 145.0,
                coverageAmount = 100000.0,
                startDate = "2023-08-15",
                expiryDate = "2024-08-15",
                status = PolicyStatus.ACTIVE,
                deductible = 750.0,
                description = "Collision, comprehensive, roadside assistance, and uninsured motorist safeguard."
            ),
            Policy(
                id = 103L,
                policyNumber = "POL-HOME-2022-44",
                name = "Apex Haven Home Protection",
                type = PolicyType.HOME,
                premium = 95.0,
                coverageAmount = 450000.0,
                startDate = "2022-04-10",
                expiryDate = "2025-04-10",
                status = PolicyStatus.ACTIVE,
                deductible = 1000.0,
                description = "Structure, personal liability, and contents protection against storm and fire."
            ),
            Policy(
                id = 104L,
                policyNumber = "POL-LIFE-2020-12",
                name = "Apex Term Life 20-Year",
                type = PolicyType.LIFE,
                premium = 65.0,
                coverageAmount = 1000000.0,
                startDate = "2020-02-01",
                expiryDate = "2024-02-01",
                status = PolicyStatus.EXPIRED,
                deductible = 0.0,
                description = "Guaranteed level premium 20-year term life protection with convertible options."
            )
        )
    )
    val policies: StateFlow<List<Policy>> = _policies.asStateFlow()

    init {
        policyDao?.let { dao ->
            coroutineScope.launch {
                try {
                    dao.getAllPolicies().collect { entities ->
                        if (entities.isNotEmpty()) {
                            _policies.value = entities.map { it.toDomainModel() }
                        } else {
                            dao.insertPolicies(_policies.value.map { it.toEntity() })
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    private val _claims = MutableStateFlow<List<Claim>>(
        listOf(
            Claim(
                id = 201L,
                claimNumber = "CLM-2024-9102",
                policyId = 102L,
                policyName = "Apex DriveGuard Premium",
                amount = 2450.0,
                filedDate = "2024-02-14",
                incidentDate = "2024-02-10",
                reason = "Minor rear bumper damage in parking lot collision",
                status = ClaimStatus.APPROVED,
                notes = "Claim approved after adjuster review. Electronic payment issued to repair facility."
            ),
            Claim(
                id = 202L,
                claimNumber = "CLM-2024-9340",
                policyId = 101L,
                policyName = "Apex Health Shield Comprehensive",
                amount = 620.0,
                filedDate = "2024-03-01",
                incidentDate = "2024-02-28",
                reason = "Specialist diagnostic MRI and consultation copay",
                status = ClaimStatus.PENDING,
                notes = "Currently under medical review by adjudicator. Expected completion in 3-5 business days."
            ),
            Claim(
                id = 203L,
                claimNumber = "CLM-2023-7811",
                policyId = 103L,
                policyName = "Apex Haven Home Protection",
                amount = 1200.0,
                filedDate = "2023-11-20",
                incidentDate = "2023-11-18",
                reason = "Roof shingle repair due to high wind storm",
                status = ClaimStatus.APPROVED,
                notes = "Inspection completed. Payout minus ₹1000 deductible disbursed."
            )
        )
    )
    val claims: StateFlow<List<Claim>> = _claims.asStateFlow()

    private val _notifications = MutableStateFlow<List<AppNotification>>(
        listOf(
            AppNotification(1, "Claim Approved", "Claim CLM-2024-9102 for ₹2,450 has been approved.", "2 hours ago"),
            AppNotification(2, "Policy Renewal Reminder", "Auto policy POL-AUTO-2023-88 renews soon.", "1 day ago"),
            AppNotification(3, "Claim Submitted", "Claim CLM-2024-9340 for ₹620 is under review.", "3 days ago")
        )
    )
    val notifications: StateFlow<List<AppNotification>> = _notifications.asStateFlow()

    private val _settings = MutableStateFlow(UserSettings())
    val settings: StateFlow<UserSettings> = _settings.asStateFlow()

    fun login(email: String): Boolean {
        _isLoggedIn.value = true
        val resolvedName = if (email.equals("akshaya162k@gmail.com", ignoreCase = true)) {
            "Akshaya Lakshmi S"
        } else if (email.contains("@")) {
            email.substringBefore("@").replace(".", " ").capitalize(Locale.ROOT)
        } else {
            "Akshaya Lakshmi S"
        }
        _currentUser.value = User(
            id = 1L,
            name = resolvedName,
            email = email,
            phone = "(555) 382-9910",
            address = "742 Evergreen Terrace, Springfield, OR",
            memberSince = "January 2023",
            policyHolderId = "APX-88219"
        )
        return true
    }

    fun signup(name: String, email: String, phone: String) {
        _isLoggedIn.value = true
        _currentUser.value = User(
            id = System.currentTimeMillis(),
            name = name,
            email = email,
            phone = phone,
            address = "100 Maple Avenue, Suite 4B",
            memberSince = "September 2024",
            policyHolderId = "APX-" + (10000..99999).random()
        )
    }

    fun logout() {
        _isLoggedIn.value = false
    }

    fun addPolicy(policy: Policy): Job? {
        _policies.value = listOf(policy) + _policies.value
        return policyDao?.let { dao ->
            coroutineScope.launch {
                try {
                    dao.insertPolicy(policy.toEntity())
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    fun updatePolicy(updated: Policy): Job? {
        _policies.value = _policies.value.map { if (it.id == updated.id) updated else it }
        return policyDao?.let { dao ->
            coroutineScope.launch {
                try {
                    dao.updatePolicy(updated.toEntity())
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    fun deletePolicy(id: Long): Job? {
        _policies.value = _policies.value.filter { it.id != id }
        return policyDao?.let { dao ->
            coroutineScope.launch {
                try {
                    dao.deletePolicyById(id)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    fun addClaim(claim: Claim) {
        _claims.value = listOf(claim) + _claims.value
        _notifications.value = listOf(
            AppNotification(
                id = System.currentTimeMillis(),
                title = "Claim Filed: ${claim.claimNumber}",
                message = "Your claim for ₹${String.format(Locale.US, "%,.2f", claim.amount)} is received and in review.",
                timestamp = "Just now"
            )
        ) + _notifications.value
    }

    fun deleteClaim(id: Long) {
        _claims.value = _claims.value.filter { it.id != id }
    }

    fun updateUser(name: String, email: String, phone: String, address: String) {
        _currentUser.value = _currentUser.value?.copy(
            name = name,
            email = email,
            phone = phone,
            address = address
        )
    }

    fun updateSettings(settings: UserSettings) {
        _settings.value = settings
    }
}
