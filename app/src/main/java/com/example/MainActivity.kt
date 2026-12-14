package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PolicyStatus
import com.example.ui.AppTab
import com.example.ui.InsuranceViewModel
import com.example.ui.components.AddEditPolicyDialog
import com.example.ui.components.ClaimDetailsDialog
import com.example.ui.components.EditProfileDialog
import com.example.ui.components.FileClaimDialog
import com.example.ui.components.NotificationsDialog
import com.example.ui.components.PolicyDetailsDialog
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ClaimsScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.PoliciesScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    private val viewModel: InsuranceViewModel by viewModels {
        InsuranceViewModel.provideFactory(application)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                InsuranceCustomerApp(viewModel = viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InsuranceCustomerApp(viewModel: InsuranceViewModel) {
    val isLoggedIn by viewModel.isLoggedIn.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val selectedTab by viewModel.selectedTab.collectAsState()
    val stats by viewModel.stats.collectAsState()
    val policies by viewModel.policies.collectAsState()
    val filteredPolicies by viewModel.filteredPolicies.collectAsState()
    val claims by viewModel.claims.collectAsState()
    val filteredClaims by viewModel.filteredClaims.collectAsState()
    val notifications by viewModel.notifications.collectAsState()
    val settings by viewModel.settings.collectAsState()

    val policySearchQuery by viewModel.policySearchQuery.collectAsState()
    val policyStatusFilter by viewModel.policyStatusFilter.collectAsState()
    val claimSearchQuery by viewModel.claimSearchQuery.collectAsState()
    val claimStatusFilter by viewModel.claimStatusFilter.collectAsState()

    val activeDetailsPolicy by viewModel.activeDetailsPolicy.collectAsState()
    val editingPolicy by viewModel.editingPolicy.collectAsState()
    val isAddPolicyOpen by viewModel.isAddPolicyDialogOpen.collectAsState()
    val activeDetailsClaim by viewModel.activeDetailsClaim.collectAsState()
    val isFileClaimOpen by viewModel.isFileClaimDialogOpen.collectAsState()
    val isNotificationsOpen by viewModel.isNotificationsDialogOpen.collectAsState()
    val isSettingsOpen by viewModel.isSettingsDialogOpen.collectAsState()
    val isEditProfileOpen by viewModel.isEditProfileDialogOpen.collectAsState()

    if (!isLoggedIn) {
        AuthScreen(
            onLogin = { email -> viewModel.login(email) },
            onSignup = { name, email, phone -> viewModel.signup(name, email, phone) }
        )
    } else {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = "Insurance Ease",
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E3A8A)
                        )
                    },
                    actions = {
                        IconButton(
                            onClick = { viewModel.isNotificationsDialogOpen.value = true },
                            modifier = Modifier.testTag("notifications_icon_button")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (notifications.isNotEmpty()) {
                                        Badge { Text(notifications.size.toString()) }
                                    }
                                }
                            ) {
                                Icon(
                                    Icons.Default.Notifications,
                                    contentDescription = "Policyholder Notifications",
                                    tint = Color(0xFF1E3A8A)
                                )
                            }
                        }
                        IconButton(
                            onClick = { viewModel.isSettingsDialogOpen.value = true },
                            modifier = Modifier.testTag("settings_icon_button")
                        ) {
                            Icon(
                                Icons.Default.Settings,
                                contentDescription = "Settings",
                                tint = Color(0xFF1E3A8A)
                            )
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.testTag("bottom_nav_bar")
                ) {
                    NavigationBarItem(
                        selected = selectedTab == AppTab.DASHBOARD && !isSettingsOpen,
                        onClick = {
                            viewModel.isSettingsDialogOpen.value = false
                            viewModel.selectTab(AppTab.DASHBOARD)
                        },
                        icon = { Icon(Icons.Default.Dashboard, contentDescription = "Dashboard") },
                        label = { Text("Dashboard") },
                        modifier = Modifier.testTag("nav_item_dashboard")
                    )
                    NavigationBarItem(
                        selected = selectedTab == AppTab.POLICIES && !isSettingsOpen,
                        onClick = {
                            viewModel.isSettingsDialogOpen.value = false
                            viewModel.selectTab(AppTab.POLICIES)
                        },
                        icon = { Icon(Icons.Default.Shield, contentDescription = "Policies") },
                        label = { Text("Policies") },
                        modifier = Modifier.testTag("nav_item_policies")
                    )
                    NavigationBarItem(
                        selected = selectedTab == AppTab.CLAIMS && !isSettingsOpen,
                        onClick = {
                            viewModel.isSettingsDialogOpen.value = false
                            viewModel.selectTab(AppTab.CLAIMS)
                        },
                        icon = { Icon(Icons.Default.Assignment, contentDescription = "Claims") },
                        label = { Text("Claims") },
                        modifier = Modifier.testTag("nav_item_claims")
                    )
                    NavigationBarItem(
                        selected = selectedTab == AppTab.PROFILE && !isSettingsOpen,
                        onClick = {
                            viewModel.isSettingsDialogOpen.value = false
                            viewModel.selectTab(AppTab.PROFILE)
                        },
                        icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                        label = { Text("Profile") },
                        modifier = Modifier.testTag("nav_item_profile")
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.TopCenter
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .widthIn(max = 640.dp)
                        .fillMaxWidth()
                ) {
                    if (isSettingsOpen) {
                        BackHandler {
                            viewModel.isSettingsDialogOpen.value = false
                        }
                        SettingsScreen(
                            settings = settings,
                            onSettingsChanged = { viewModel.updateSettings(it) },
                            onClose = { viewModel.isSettingsDialogOpen.value = false },
                            onLogout = {
                                viewModel.isSettingsDialogOpen.value = false
                                viewModel.logout()
                            }
                        )
                    } else {
                        if (selectedTab != AppTab.DASHBOARD) {
                            BackHandler {
                                viewModel.selectTab(AppTab.DASHBOARD)
                            }
                        }
                        when (selectedTab) {
                        AppTab.DASHBOARD -> DashboardScreen(
                            user = currentUser,
                            stats = stats,
                            activePolicies = policies.filter { it.status == PolicyStatus.ACTIVE },
                            recentClaims = claims,
                            onSelectTab = { viewModel.selectTab(it) },
                            onViewPolicyDetails = { viewModel.activeDetailsPolicy.value = it },
                            onViewClaimDetails = { viewModel.activeDetailsClaim.value = it },
                            onOpenFileClaim = { viewModel.isFileClaimDialogOpen.value = true },
                            onOpenAddPolicy = { viewModel.isAddPolicyDialogOpen.value = true }
                        )

                        AppTab.POLICIES -> PoliciesScreen(
                            policies = filteredPolicies,
                            searchQuery = policySearchQuery,
                            statusFilter = policyStatusFilter,
                            onSearchChange = { viewModel.setPolicySearchQuery(it) },
                            onStatusFilterChange = { viewModel.setPolicyStatusFilter(it) },
                            onAddPolicy = { viewModel.isAddPolicyDialogOpen.value = true },
                            onViewDetails = { viewModel.activeDetailsPolicy.value = it },
                            onEditPolicy = { viewModel.editingPolicy.value = it },
                            onDeletePolicy = { viewModel.deletePolicy(it) }
                        )

                        AppTab.CLAIMS -> ClaimsScreen(
                            claims = filteredClaims,
                            searchQuery = claimSearchQuery,
                            statusFilter = claimStatusFilter,
                            onSearchChange = { viewModel.setClaimSearchQuery(it) },
                            onStatusFilterChange = { viewModel.setClaimStatusFilter(it) },
                            onFileClaim = { viewModel.isFileClaimDialogOpen.value = true },
                            onViewDetails = { viewModel.activeDetailsClaim.value = it },
                            onDeleteClaim = { viewModel.deleteClaim(it) }
                        )

                        AppTab.PROFILE -> ProfileScreen(
                            user = currentUser,
                            totalActiveCoverage = stats.totalActiveCoverage,
                            activePoliciesCount = stats.activePolicies,
                            onEditProfile = { viewModel.isEditProfileDialogOpen.value = true },
                            onOpenSettings = { viewModel.isSettingsDialogOpen.value = true },
                            onLogout = { viewModel.logout() }
                        )
                    }
                }
            }
        }
    }

        // Active Dialogs
        if (activeDetailsPolicy != null) {
            PolicyDetailsDialog(
                policy = activeDetailsPolicy!!,
                onDismiss = { viewModel.activeDetailsPolicy.value = null },
                onEdit = {
                    val target = activeDetailsPolicy
                    viewModel.activeDetailsPolicy.value = null
                    viewModel.editingPolicy.value = target
                },
                onDelete = {
                    viewModel.deletePolicy(activeDetailsPolicy!!.id)
                }
            )
        }

        if (isAddPolicyOpen) {
            AddEditPolicyDialog(
                initialPolicy = null,
                onDismiss = { viewModel.isAddPolicyDialogOpen.value = false },
                onSave = { name, type, premium, coverage, deductible, desc ->
                    viewModel.createPolicy(name, type, premium, coverage, deductible, desc)
                }
            )
        }

        if (editingPolicy != null) {
            AddEditPolicyDialog(
                initialPolicy = editingPolicy,
                onDismiss = { viewModel.editingPolicy.value = null },
                onSave = { name, type, premium, coverage, deductible, desc ->
                    viewModel.updatePolicy(
                        editingPolicy!!.copy(
                            name = name,
                            type = type,
                            premium = premium,
                            coverageAmount = coverage,
                            deductible = deductible,
                            description = desc
                        )
                    )
                }
            )
        }

        if (isFileClaimOpen) {
            FileClaimDialog(
                policies = policies.filter { it.status == PolicyStatus.ACTIVE },
                onDismiss = { viewModel.isFileClaimDialogOpen.value = false },
                onSubmit = { policyId, amount, incidentDate, reason ->
                    viewModel.fileClaim(policyId, amount, incidentDate, reason)
                }
            )
        }

        if (activeDetailsClaim != null) {
            ClaimDetailsDialog(
                claim = activeDetailsClaim!!,
                onDismiss = { viewModel.activeDetailsClaim.value = null },
                onDelete = { viewModel.deleteClaim(activeDetailsClaim!!.id) }
            )
        }

        if (isNotificationsOpen) {
            NotificationsDialog(
                notifications = notifications,
                onDismiss = { viewModel.isNotificationsDialogOpen.value = false }
            )
        }

        if (isEditProfileOpen && currentUser != null) {
            EditProfileDialog(
                currentUser = currentUser!!,
                onDismiss = { viewModel.isEditProfileDialogOpen.value = false },
                onSave = { name, email, phone, address ->
                    viewModel.updateProfile(name, email, phone, address)
                }
            )
        }
    }
}

// Retained for GreetingScreenshotTest backward compatibility
@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(text = "Hello $name!", modifier = modifier)
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    MyApplicationTheme {
        Greeting("Android")
    }
}
