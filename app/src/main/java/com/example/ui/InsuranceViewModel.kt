package com.example.ui

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.InsuranceApplication
import com.example.data.AppNotification
import com.example.data.Claim
import com.example.data.ClaimStatus
import com.example.data.InsuranceRepository
import com.example.data.Policy
import com.example.data.PolicyStatus
import com.example.data.PolicyType
import com.example.data.User
import com.example.data.UserSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class AppTab(val title: String) {
    DASHBOARD("Dashboard"),
    POLICIES("My Policies"),
    CLAIMS("Claims"),
    PROFILE("Profile")
}

data class DashboardStats(
    val totalPolicies: Int = 0,
    val activePolicies: Int = 0,
    val pendingClaims: Int = 0,
    val approvedClaims: Int = 0,
    val totalActiveCoverage: Double = 0.0,
    val totalMonthlyPremium: Double = 0.0
)

class InsuranceViewModel(
    private val repository: InsuranceRepository = InsuranceRepository()
) : ViewModel() {

    val currentUser: StateFlow<User?> = repository.currentUser
    val isLoggedIn: StateFlow<Boolean> = repository.isLoggedIn
    val policies: StateFlow<List<Policy>> = repository.policies
    val claims: StateFlow<List<Claim>> = repository.claims
    val notifications: StateFlow<List<AppNotification>> = repository.notifications
    val settings: StateFlow<UserSettings> = repository.settings

    private val _selectedTab = MutableStateFlow(AppTab.DASHBOARD)
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

    private val _policySearchQuery = MutableStateFlow("")
    val policySearchQuery: StateFlow<String> = _policySearchQuery.asStateFlow()

    private val _policyStatusFilter = MutableStateFlow<PolicyStatus?>(null)
    val policyStatusFilter: StateFlow<PolicyStatus?> = _policyStatusFilter.asStateFlow()

    private val _claimSearchQuery = MutableStateFlow("")
    val claimSearchQuery: StateFlow<String> = _claimSearchQuery.asStateFlow()

    private val _claimStatusFilter = MutableStateFlow<ClaimStatus?>(null)
    val claimStatusFilter: StateFlow<ClaimStatus?> = _claimStatusFilter.asStateFlow()

    // Dialog States
    val activeDetailsPolicy = MutableStateFlow<Policy?>(null)
    val editingPolicy = MutableStateFlow<Policy?>(null)
    val isAddPolicyDialogOpen = MutableStateFlow(false)

    val activeDetailsClaim = MutableStateFlow<Claim?>(null)
    val isFileClaimDialogOpen = MutableStateFlow(false)

    val isNotificationsDialogOpen = MutableStateFlow(false)
    val isSettingsDialogOpen = MutableStateFlow(false)
    val isEditProfileDialogOpen = MutableStateFlow(false)

    val filteredPolicies = combine(
        policies,
        _policySearchQuery,
        _policyStatusFilter
    ) { policyList, query, filter ->
        policyList.filter { policy ->
            val matchesQuery = query.isBlank() ||
                policy.name.contains(query, ignoreCase = true) ||
                policy.policyNumber.contains(query, ignoreCase = true)
            val matchesFilter = filter == null || policy.status == filter
            matchesQuery && matchesFilter
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredClaims = combine(
        claims,
        _claimSearchQuery,
        _claimStatusFilter
    ) { claimList, query, filter ->
        claimList.filter { claim ->
            val matchesQuery = query.isBlank() ||
                claim.policyName.contains(query, ignoreCase = true) ||
                claim.claimNumber.contains(query, ignoreCase = true) ||
                claim.reason.contains(query, ignoreCase = true)
            val matchesFilter = filter == null || claim.status == filter
            matchesQuery && matchesFilter
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val stats: StateFlow<DashboardStats> = combine(
        policies,
        claims
    ) { policyList, claimList ->
        val active = policyList.filter { it.status == PolicyStatus.ACTIVE }
        DashboardStats(
            totalPolicies = policyList.size,
            activePolicies = active.size,
            pendingClaims = claimList.count { it.status == ClaimStatus.PENDING },
            approvedClaims = claimList.count { it.status == ClaimStatus.APPROVED },
            totalActiveCoverage = active.sumOf { it.coverageAmount },
            totalMonthlyPremium = active.sumOf { it.premium }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardStats())

    fun selectTab(tab: AppTab) {
        _selectedTab.value = tab
    }

    fun setPolicySearchQuery(query: String) {
        _policySearchQuery.value = query
    }

    fun setPolicyStatusFilter(status: PolicyStatus?) {
        _policyStatusFilter.value = status
    }

    fun setClaimSearchQuery(query: String) {
        _claimSearchQuery.value = query
    }

    fun setClaimStatusFilter(status: ClaimStatus?) {
        _claimStatusFilter.value = status
    }

    fun login(email: String): Boolean = repository.login(email)

    fun signup(name: String, email: String, phone: String) = repository.signup(name, email, phone)

    fun logout() = repository.logout()

    fun createPolicy(name: String, type: PolicyType, premium: Double, coverage: Double, deductible: Double, description: String) {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val nextYear = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(System.currentTimeMillis() + 365L * 24 * 60 * 60 * 1000))
        val newPolicy = Policy(
            id = System.currentTimeMillis(),
            policyNumber = "POL-" + type.name.take(4) + "-" + (1000..9999).random(),
            name = name,
            type = type,
            premium = premium,
            coverageAmount = coverage,
            startDate = today,
            expiryDate = nextYear,
            status = PolicyStatus.ACTIVE,
            deductible = deductible,
            description = description.ifBlank { "Full protection under Insurance Ease policy terms." }
        )
        repository.addPolicy(newPolicy)
        isAddPolicyDialogOpen.value = false
    }

    fun updatePolicy(policy: Policy) {
        repository.updatePolicy(policy)
        editingPolicy.value = null
    }

    fun deletePolicy(id: Long) {
        repository.deletePolicy(id)
        if (activeDetailsPolicy.value?.id == id) activeDetailsPolicy.value = null
        if (editingPolicy.value?.id == id) editingPolicy.value = null
    }

    fun fileClaim(policyId: Long, amount: Double, incidentDate: String, reason: String) {
        val policy = policies.value.find { it.id == policyId } ?: return
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val newClaim = Claim(
            id = System.currentTimeMillis(),
            claimNumber = "CLM-2024-" + (1000..9999).random(),
            policyId = policy.id,
            policyName = policy.name,
            amount = amount,
            filedDate = today,
            incidentDate = incidentDate.ifBlank { today },
            reason = reason,
            status = ClaimStatus.PENDING,
            notes = "Claim submitted online via customer portal. Under adjudicator initial evaluation."
        )
        repository.addClaim(newClaim)
        isFileClaimDialogOpen.value = false
    }

    fun deleteClaim(id: Long) {
        repository.deleteClaim(id)
        if (activeDetailsClaim.value?.id == id) activeDetailsClaim.value = null
    }

    fun updateProfile(name: String, email: String, phone: String, address: String) {
        repository.updateUser(name, email, phone, address)
        isEditProfileDialogOpen.value = false
    }

    fun updateSettings(settings: UserSettings) {
        repository.updateSettings(settings)
    }

    companion object {
        fun provideFactory(application: Application): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val app = application as? InsuranceApplication
                val repo = app?.repository ?: InsuranceRepository()
                return InsuranceViewModel(repo) as T
            }
        }
    }
}
