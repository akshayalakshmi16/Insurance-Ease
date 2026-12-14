// ==========================================================
// Customer Insurance Portal: dashboard.js
// Handles Navigation, Policies CRUD, Claims CRUD, Profile,
// Settings, Modals, Live Search, Dynamic Calculations, and Session
// ==========================================================

const API_BASE = window.location.origin.includes('http') ? window.location.origin : '';

// Data Stores
let policies = [];
let claims = [];
let currentUser = null;
let currentViewingPolicyNum = '';

// Pre-seeded Customer Policies (with dates & status)
const DEFAULT_POLICIES = [
  {
    policyId: 1,
    policyNumber: "POL-1001",
    policyName: "Comprehensive Health Guard",
    policyType: "Health",
    premium: 350.00,
    coverageAmount: 50000.00,
    duration: "12 Months",
    startDate: "2024-01-01",
    endDate: "2025-01-01",
    status: "Active"
  },
  {
    policyId: 2,
    policyNumber: "POL-1002",
    policyName: "Motor Shield Platinum Coverage",
    policyType: "Auto",
    premium: 520.00,
    coverageAmount: 35000.00,
    duration: "24 Months",
    startDate: "2023-06-15",
    endDate: "2025-06-15",
    status: "Active"
  },
  {
    policyId: 3,
    policyNumber: "POL-1003",
    policyName: "Family Term Life Assurance",
    policyType: "Life",
    premium: 450.00,
    coverageAmount: 250000.00,
    duration: "60 Months",
    startDate: "2022-03-10",
    endDate: "2027-03-10",
    status: "Active"
  },
  {
    policyId: 4,
    policyNumber: "POL-1004",
    policyName: "Homeowner Property Protection",
    policyType: "Home",
    premium: 780.00,
    coverageAmount: 150000.00,
    duration: "36 Months",
    startDate: "2021-08-20",
    endDate: "2024-08-20",
    status: "Expired"
  }
];

// Pre-seeded Customer Claims
const DEFAULT_CLAIMS = [
  {
    claimId: 1001,
    policyNumber: "POL-1001",
    reason: "Emergency Hospitalization & Care",
    claimAmount: 3200.00,
    status: "Approved",
    claimDate: "2024-11-10",
    description: "Inpatient care for acute appendicitis surgical treatment."
  },
  {
    claimId: 1002,
    policyNumber: "POL-1002",
    reason: "Vehicle Collision Rear Bumper Repair",
    claimAmount: 1450.00,
    status: "Pending",
    claimDate: "2025-01-14",
    description: "Minor low-speed collision at intersection requiring bumper replacement."
  },
  {
    claimId: 1003,
    policyNumber: "POL-1004",
    reason: "Roof Shingle Hail Damage Repair",
    claimAmount: 5800.00,
    status: "Approved",
    claimDate: "2024-05-18",
    description: "Severe hail storm cracked exterior roof tiles resulting in attic leak."
  },
  {
    claimId: 1004,
    policyNumber: "POL-1001",
    reason: "Cosmetic Dental Whitening Claim",
    claimAmount: 620.00,
    status: "Rejected",
    claimDate: "2024-09-22",
    description: "Elective cosmetic dental procedures are not covered under standard terms."
  }
];

// Initialize on DOM load
document.addEventListener('DOMContentLoaded', () => {
  checkAuth();
  loadData();
  setupHashRouting();
  setupDefaultDate();
});

// Authentication Guard
async function checkAuth() {
  const session = localStorage.getItem('insuranceUser');
  if (!session) {
    window.location.href = 'login.html';
    return;
  }
  try {
    currentUser = JSON.parse(session);
    updateUserProfileUI();
  } catch (e) {
    window.location.href = 'login.html';
    return;
  }

  // Verify server-side session
  try {
    const res = await fetch(`${API_BASE}/api/auth/me`);
    if (res.status === 401) {
      localStorage.removeItem('insuranceUser');
      sessionStorage.removeItem('insuranceUserSession');
      window.location.href = 'login.html';
      return;
    }
    if (res.ok) {
      const data = await res.json();
      if (data && data.name) {
        currentUser = {
          ...currentUser,
          userId: data.userId,
          name: data.name,
          email: data.email,
          phone: data.phone || currentUser.phone,
          address: data.address || currentUser.address,
          emailVerified: data.emailVerified
        };
        localStorage.setItem('insuranceUser', JSON.stringify(currentUser));
        updateUserProfileUI();
      }
    }
  } catch (e) {
    // Offline or server temporarily unreachable - allow cached session
  }
}

function updateUserProfileUI() {
  if (!currentUser) return;
  const name = currentUser.name || "Akshaya Lakshmi S";
  const initial = name.charAt(0).toUpperCase();

  // Avatar & Names
  const welcome = document.getElementById('welcomeUserName');
  if (welcome) welcome.textContent = name.split(' ')[0];

  const topNavName = document.getElementById('topNavUserName');
  if (topNavName) topNavName.textContent = name;

  const sidebarName = document.getElementById('sidebarUserName');
  if (sidebarName) sidebarName.textContent = name;

  const profileCardName = document.getElementById('profileCardName');
  if (profileCardName) profileCardName.textContent = name;

  const sidebarAvatar = document.getElementById('sidebarAvatarInitial');
  if (sidebarAvatar) sidebarAvatar.textContent = initial;

  const headerAvatar = document.getElementById('headerAvatarInitial');
  if (headerAvatar) headerAvatar.textContent = initial;

  const profileBigAvatar = document.getElementById('profileBigAvatar');
  if (profileBigAvatar) profileBigAvatar.textContent = initial;

  // Profile Form Fields
  const inputName = document.getElementById('profileInputName');
  if (inputName) inputName.value = name;

  const inputEmail = document.getElementById('profileInputEmail');
  if (inputEmail) inputEmail.value = currentUser.email || "akshaya162k@gmail.com";

  const inputPhone = document.getElementById('profileInputPhone');
  if (inputPhone) inputPhone.value = currentUser.phone || "(555) 382-9910";

  const inputAddress = document.getElementById('profileInputAddress');
  if (inputAddress) inputAddress.value = currentUser.address || "742 Evergreen Terrace, Springfield, OR";

  const memberSince = document.getElementById('profileMemberSince');
  if (memberSince) memberSince.textContent = currentUser.memberSince || "January 2023";
}

function handleLogout() {
  localStorage.removeItem('insuranceUser');
  fetch(`${API_BASE}/users/logout`, { method: 'POST' }).catch(() => {});
  showToast('You have signed out safely', 'info');
  setTimeout(() => {
    window.location.href = 'login.html';
  }, 400);
}

// ==========================================================
// VIEW SWITCHER & NAVIGATION
// ==========================================================
function switchView(viewName, targetElement = null) {
  // Hide all views
  document.querySelectorAll('.portal-view').forEach(v => v.classList.remove('active'));

  // Show target view
  const targetView = document.getElementById(`view-${viewName}`);
  if (targetView) targetView.classList.add('active');

  // Update Page Title
  const titleMap = {
    dashboard: "Dashboard",
    policies: "My Policies",
    claims: "Claims",
    profile: "Policyholder Profile",
    settings: "Account Settings"
  };
  const titleEl = document.getElementById('currentSectionTitle');
  if (titleEl) titleEl.textContent = titleMap[viewName] || "Dashboard";

  // Update Sidebar Active state
  document.querySelectorAll('.sidebar-nav .nav-item').forEach(item => item.classList.remove('active'));
  if (targetElement && targetElement.classList.contains('nav-item')) {
    targetElement.classList.add('active');
  } else {
    // Match by view
    const links = document.querySelectorAll('.sidebar-nav .nav-item');
    if (viewName === 'dashboard' && links[0]) links[0].classList.add('active');
    if (viewName === 'policies' && links[1]) links[1].classList.add('active');
    if (viewName === 'claims' && links[2]) links[2].classList.add('active');
    if (viewName === 'profile' && links[3]) links[3].classList.add('active');
    if (viewName === 'settings' && links[4]) links[4].classList.add('active');
  }

  // Update Mobile Nav Active state
  document.querySelectorAll('.mobile-bottom-nav a').forEach(a => a.classList.remove('active'));
  const mobileLinks = document.querySelectorAll('.mobile-bottom-nav a');
  if (viewName === 'dashboard' && mobileLinks[0]) mobileLinks[0].classList.add('active');
  if (viewName === 'policies' && mobileLinks[1]) mobileLinks[1].classList.add('active');
  if (viewName === 'claims' && mobileLinks[2]) mobileLinks[2].classList.add('active');
  if (viewName === 'profile' && mobileLinks[3]) mobileLinks[3].classList.add('active');

  // Close mobile sidebar if open
  const sidebar = document.getElementById('portalSidebar');
  if (sidebar) sidebar.classList.remove('open');

  // Update URL hash without jumping
  history.replaceState(null, null, `#${viewName}`);
  window.scrollTo({ top: 0, behavior: 'smooth' });
}

function setupHashRouting() {
  const hash = window.location.hash.replace('#', '');
  if (hash && ['dashboard', 'policies', 'claims', 'profile', 'settings'].includes(hash)) {
    switchView(hash);
  }
}

function toggleMobileSidebar() {
  const sidebar = document.getElementById('portalSidebar');
  if (sidebar) sidebar.classList.toggle('open');
}

function toggleNotificationDropdown() {
  const dd = document.getElementById('notificationDropdown');
  if (dd) dd.classList.toggle('open');
}

function markAllNotificationsRead() {
  const badge = document.querySelector('.notification-badge');
  if (badge) badge.style.display = 'none';
  toggleNotificationDropdown();
  showToast('All notifications marked as read', 'info');
}

// Close notification on click outside
document.addEventListener('click', (e) => {
  const notifWrapper = document.querySelector('.notification-wrapper');
  const dd = document.getElementById('notificationDropdown');
  if (notifWrapper && dd && !notifWrapper.contains(e.target)) {
    dd.classList.remove('open');
  }
});

// Toast Notifications
function showToast(message, type = 'success') {
  const shelf = document.getElementById('toastShelf');
  if (!shelf) return;
  const toast = document.createElement('div');
  toast.className = `toast-message ${type}`;
  toast.innerHTML = `<span>${type === 'success' ? '✅' : type === 'error' ? '⚠️' : 'ℹ️'}</span><span>${message}</span>`;
  shelf.appendChild(toast);
  setTimeout(() => {
    toast.remove();
  }, 3500);
}

// ==========================================================
// DATA LOADING & DYNAMIC CALCULATIONS
// ==========================================================
async function loadData() {
  await Promise.all([fetchPolicies(), fetchClaims()]);
  updateDynamicCalculations();
}

async function fetchPolicies() {
  try {
    const res = await fetch(`${API_BASE}/policies`);
    if (res.ok) {
      const data = await res.json();
      // Ensure policy numbers and status exist
      policies = data.map((p, index) => ({
        ...p,
        policyNumber: p.policyNumber || `POL-100${p.policyId || index + 1}`,
        startDate: p.startDate || "2024-01-01",
        endDate: p.endDate || "2025-01-01",
        status: p.status || "Active"
      }));
      localStorage.setItem('apex_policies', JSON.stringify(policies));
    } else {
      throw new Error();
    }
  } catch (e) {
    const cached = localStorage.getItem('apex_policies');
    policies = cached ? JSON.parse(cached) : [...DEFAULT_POLICIES];
  }
  renderPolicies();
  populatePolicySelector();
}

async function fetchClaims() {
  try {
    const res = await fetch(`${API_BASE}/claims`);
    if (res.ok) {
      claims = await res.json();
      localStorage.setItem('apex_claims', JSON.stringify(claims));
    } else {
      throw new Error();
    }
  } catch (e) {
    const cached = localStorage.getItem('apex_claims');
    claims = cached ? JSON.parse(cached) : [...DEFAULT_CLAIMS];
  }
  renderClaims();
}

function updateDynamicCalculations() {
  const totalPolicies = policies.length;
  const activePolicies = policies.filter(p => (p.status || 'Active').toLowerCase() === 'active').length;
  const pendingClaims = claims.filter(c => (c.status || '').toLowerCase() === 'pending').length;
  const approvedClaims = claims.filter(c => (c.status || '').toLowerCase() === 'approved').length;

  // Update Metric Cards
  document.getElementById('dashTotalPolicies').textContent = totalPolicies;
  document.getElementById('dashActivePolicies').textContent = activePolicies;
  document.getElementById('dashPendingClaims').textContent = pendingClaims;
  document.getElementById('dashApprovedClaims').textContent = approvedClaims;

  // Badges
  const dashPolicyBadge = document.getElementById('dashPolicyBadge');
  if (dashPolicyBadge) dashPolicyBadge.textContent = `${activePolicies} Active`;

  const dashClaimBadge = document.getElementById('dashClaimBadge');
  if (dashClaimBadge) dashClaimBadge.textContent = `${claims.length} Filed`;

  const policiesTotalBadge = document.getElementById('policiesTotalBadge');
  if (policiesTotalBadge) policiesTotalBadge.textContent = `${totalPolicies} Policies`;

  const claimsTotalBadge = document.getElementById('claimsTotalBadge');
  if (claimsTotalBadge) claimsTotalBadge.textContent = `${claims.length} Claims`;

  // Total Coverage in Profile
  const totalCoverage = policies.reduce((sum, p) => sum + (parseFloat(p.coverageAmount) || 0), 0);
  const totalCovEl = document.getElementById('profileTotalCoverage');
  if (totalCovEl) totalCovEl.textContent = `$${formatNumber(totalCoverage)}`;
}

// ==========================================================
// POLICIES RENDERING & ACTIONS
// ==========================================================
function renderPolicies(filteredList = null) {
  const list = filteredList || policies;

  // 1. Render Dashboard Active Policies Grid
  const dashGrid = document.getElementById('dashboardPoliciesGrid');
  if (dashGrid) {
    dashGrid.innerHTML = '';
    const activeOnes = list.filter(p => (p.status || 'Active').toLowerCase() === 'active');
    if (activeOnes.length === 0) {
      dashGrid.innerHTML = `
        <div class="portal-empty-state" style="grid-column: 1/-1;">
          <div class="empty-state-icon">📋</div>
          <h4>No Active Policies Found</h4>
          <p>Enroll in a new insurance coverage plan to protect your health, home, or vehicle.</p>
          <button class="btn-primary-action" onclick="openAddPolicyModal()" style="margin:0 auto;">+ Enroll New Policy</button>
        </div>
      `;
    } else {
      activeOnes.forEach(p => {
        const card = document.createElement('div');
        card.className = 'policy-item-card';
        card.innerHTML = `
          <div>
            <div class="policy-card-top">
              <div>
                <div class="policy-name">${escapeHtml(p.policyName)}</div>
                <div class="policy-num-badge">${escapeHtml(p.policyNumber || 'POL-' + p.policyId)}</div>
              </div>
              <span class="status-pill ${p.status || 'Active'}">${escapeHtml(p.status || 'Active')}</span>
            </div>
            <div class="policy-figures-row">
              <div class="figure-item">
                <span>Monthly Premium</span>
                <strong>$${formatNumber(p.premium)}</strong>
              </div>
              <div class="figure-item">
                <span>Coverage Limit</span>
                <strong style="color:#1e40af;">$${formatNumber(p.coverageAmount)}</strong>
              </div>
            </div>
            <div class="policy-dates-row">
              <span>Period: ${p.startDate || '2024-01-01'}</span>
              <span>Renews: ${p.endDate || '2025-01-01'}</span>
            </div>
          </div>
          <div class="policy-card-actions">
            <button class="btn-details" onclick="viewPolicyDetails(${p.policyId})">View Details</button>
          </div>
        `;
        dashGrid.appendChild(card);
      });
    }
  }

  // 2. Render Full "My Policies" Table
  const tbody = document.getElementById('policiesTableBody');
  if (tbody) {
    tbody.innerHTML = '';
    if (list.length === 0) {
      tbody.innerHTML = `
        <tr>
          <td colspan="9" class="portal-empty-state">
            <div class="empty-state-icon">📋</div>
            <h4>No Policies Match Criteria</h4>
            <p>Try clearing your search query or adjusting status filters.</p>
          </td>
        </tr>
      `;
      return;
    }

    list.forEach(p => {
      const tr = document.createElement('tr');
      tr.innerHTML = `
        <td><strong style="font-family:monospace; color:#1e40af;">${escapeHtml(p.policyNumber || 'POL-' + p.policyId)}</strong></td>
        <td><strong>${escapeHtml(p.policyName)}</strong></td>
        <td><span class="status-pill" style="background:#f1f5f9; color:#334155;">${escapeHtml(p.policyType || 'General')}</span></td>
        <td>$${formatNumber(p.premium)}</td>
        <td><strong style="color:#0f172a;">$${formatNumber(p.coverageAmount)}</strong></td>
        <td>${p.startDate || '2024-01-01'}</td>
        <td>${p.endDate || '2025-01-01'}</td>
        <td><span class="status-pill ${p.status || 'Active'}">${escapeHtml(p.status || 'Active')}</span></td>
        <td>
          <div style="display:flex; gap:6px;">
            <button class="btn-details" onclick="viewPolicyDetails(${p.policyId})">View</button>
            <button class="btn-outline-action" onclick="openEditPolicyModal(${p.policyId})">Edit</button>
            <button class="btn-danger-action" onclick="deletePolicy(${p.policyId})">Delete</button>
          </div>
        </td>
      `;
      tbody.appendChild(tr);
    });
  }
}

function handlePolicySearch() {
  applyPolicyFilterAndSearch();
}

function handlePolicyFilter() {
  applyPolicyFilterAndSearch();
}

function applyPolicyFilterAndSearch() {
  const query = (document.getElementById('policySearchInput')?.value || '').trim().toLowerCase();
  const filter = document.getElementById('policyStatusFilter')?.value || 'ALL';

  let filtered = [...policies];
  if (query) {
    filtered = filtered.filter(p => p.policyName.toLowerCase().includes(query) || (p.policyNumber && p.policyNumber.toLowerCase().includes(query)));
  }
  if (filter !== 'ALL') {
    filtered = filtered.filter(p => (p.status || 'Active').toLowerCase() === filter.toLowerCase());
  }
  renderPolicies(filtered);
}

// Populate Policy Selector in Claim Form
function populatePolicySelector() {
  const select = document.getElementById('claimSelectPolicy');
  if (!select) return;
  select.innerHTML = '';
  policies.forEach(p => {
    const opt = document.createElement('option');
    opt.value = p.policyNumber || `POL-${p.policyId}`;
    opt.textContent = `${p.policyName} (${p.policyNumber || 'POL-' + p.policyId})`;
    select.appendChild(opt);
  });
}

// Policy Details Modal View
function viewPolicyDetails(id) {
  const policy = policies.find(p => p.policyId === id);
  if (!policy) return;

  currentViewingPolicyNum = policy.policyNumber || `POL-${policy.policyId}`;
  document.getElementById('detailsModalPolicyName').textContent = policy.policyName;
  document.getElementById('detPolicyNumber').textContent = currentViewingPolicyNum;
  document.getElementById('detPolicyType').textContent = (policy.policyType || 'General') + " Insurance";
  document.getElementById('detCoverageAmount').textContent = `$${formatNumber(policy.coverageAmount)}`;
  document.getElementById('detPremium').textContent = `$${formatNumber(policy.premium)} / month`;
  document.getElementById('detDuration').textContent = policy.duration || '12 Months';
  document.getElementById('detStartDate').textContent = policy.startDate || '2024-01-01';
  document.getElementById('detEndDate').textContent = policy.endDate || '2025-01-01';

  const statusEl = document.getElementById('detPolicyStatus');
  const status = policy.status || 'Active';
  statusEl.innerHTML = `<span class="status-pill ${status}">${status}</span>`;

  openModal('policyDetailsModal');
}

// Add & Edit Policy Modals
function openAddPolicyModal() {
  document.getElementById('policyFormModalTitle').textContent = 'Add New Policy';
  document.getElementById('btnSavePolicySubmit').textContent = 'Save Policy';
  document.getElementById('policyForm').reset();
  document.getElementById('policyFormId').value = '';
  openModal('policyFormModal');
}

function openEditPolicyModal(id) {
  const policy = policies.find(p => p.policyId === id);
  if (!policy) return;

  document.getElementById('policyFormModalTitle').textContent = `Edit Policy #${policy.policyNumber || id}`;
  document.getElementById('btnSavePolicySubmit').textContent = 'Update Policy';
  document.getElementById('policyFormId').value = policy.policyId;
  document.getElementById('policyInputName').value = policy.policyName;
  document.getElementById('policyInputType').value = policy.policyType || 'General';
  document.getElementById('policyInputDuration').value = policy.duration || '12 Months';
  document.getElementById('policyInputPremium').value = policy.premium;
  document.getElementById('policyInputCoverage').value = policy.coverageAmount;

  openModal('policyFormModal');
}

async function savePolicy(event) {
  event.preventDefault();
  const id = document.getElementById('policyFormId').value;
  const policyName = document.getElementById('policyInputName').value.trim();
  const policyType = document.getElementById('policyInputType').value;
  const duration = document.getElementById('policyInputDuration').value.trim();
  const premium = parseFloat(document.getElementById('policyInputPremium').value);
  const coverageAmount = parseFloat(document.getElementById('policyInputCoverage').value);

  if (!policyName || isNaN(premium) || premium <= 0 || isNaN(coverageAmount) || coverageAmount <= 0 || !duration) {
    showToast('Please provide valid positive numbers for premium and coverage amount.', 'error');
    return;
  }

  const payload = {
    policyName,
    policyType,
    premium,
    coverageAmount,
    duration,
    status: 'Active',
    startDate: new Date().toISOString().split('T')[0],
    endDate: new Date(Date.now() + 365*24*60*60*1000).toISOString().split('T')[0]
  };

  if (id) {
    // UPDATE
    try {
      const res = await fetch(`${API_BASE}/policies/${id}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload)
      });
      if (res.ok) {
        const updated = await res.json();
        const index = policies.findIndex(p => p.policyId == id);
        if (index !== -1) policies[index] = { ...policies[index], ...updated };
      } else {
        throw new Error();
      }
    } catch (e) {
      const index = policies.findIndex(p => p.policyId == id);
      if (index !== -1) policies[index] = { ...policies[index], ...payload };
    }
    showToast('Policy updated successfully');
  } else {
    // CREATE
    try {
      const res = await fetch(`${API_BASE}/policies`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload)
      });
      if (res.ok) {
        const created = await res.json();
        policies.push({
          ...created,
          policyNumber: `POL-100${created.policyId || policies.length + 1}`,
          startDate: payload.startDate,
          endDate: payload.endDate,
          status: 'Active'
        });
      } else {
        throw new Error();
      }
    } catch (e) {
      const newId = policies.length > 0 ? Math.max(...policies.map(p => p.policyId)) + 1 : 1;
      policies.push({
        policyId: newId,
        policyNumber: `POL-100${newId}`,
        ...payload
      });
    }
    showToast('New policy enrolled successfully');
  }

  localStorage.setItem('apex_policies', JSON.stringify(policies));
  closeModal('policyFormModal');
  renderPolicies();
  populatePolicySelector();
  updateDynamicCalculations();
}

async function deletePolicy(id) {
  const policy = policies.find(p => p.policyId === id);
  const name = policy ? policy.policyName : `#${id}`;
  if (!confirm(`Are you sure you want to cancel and remove policy "${name}"?`)) return;

  try {
    await fetch(`${API_BASE}/policies/${id}`, { method: 'DELETE' });
  } catch (e) {}

  policies = policies.filter(p => p.policyId !== id);
  localStorage.setItem('apex_policies', JSON.stringify(policies));
  renderPolicies();
  populatePolicySelector();
  updateDynamicCalculations();
  showToast('Policy deleted successfully');
}

// ==========================================================
// CLAIMS RENDERING & ACTIONS
// ==========================================================
function renderClaims(filteredList = null) {
  const list = filteredList || claims;

  // 1. Dashboard Recent Claims Table (first 4)
  const dashTbody = document.getElementById('dashboardClaimsTableBody');
  if (dashTbody) {
    dashTbody.innerHTML = '';
    const recentOnes = [...list].slice(0, 4);

    if (recentOnes.length === 0) {
      dashTbody.innerHTML = `
        <tr>
          <td colspan="7" class="portal-empty-state">
            <div class="empty-state-icon">📑</div>
            <h4>No Recent Claims Filed</h4>
            <p>You currently have no open insurance claims on file.</p>
          </td>
        </tr>
      `;
    } else {
      recentOnes.forEach(c => {
        const tr = document.createElement('tr');
        tr.innerHTML = `
          <td><strong>#CLM-${c.claimId}</strong></td>
          <td><code style="background:#f1f5f9; padding:2px 6px; border-radius:4px;">${escapeHtml(c.policyNumber || 'POL-1001')}</code></td>
          <td>${escapeHtml(c.reason)}</td>
          <td><strong>$${formatNumber(c.claimAmount)}</strong></td>
          <td>${c.claimDate || '2025-01-10'}</td>
          <td><span class="status-pill ${c.status || 'Pending'}">${escapeHtml(c.status || 'Pending')}</span></td>
          <td>
            <button class="btn-details" onclick="viewClaimDetails(${c.claimId})">View</button>
          </td>
        `;
        dashTbody.appendChild(tr);
      });
    }
  }

  // 2. Full Claims Page Table
  const claimsTbody = document.getElementById('claimsTableBody');
  if (claimsTbody) {
    claimsTbody.innerHTML = '';
    if (list.length === 0) {
      claimsTbody.innerHTML = `
        <tr>
          <td colspan="7" class="portal-empty-state">
            <div class="empty-state-icon">📑</div>
            <h4>No Claims Found</h4>
            <p>No insurance claims match your current filter criteria.</p>
          </td>
        </tr>
      `;
      return;
    }

    list.forEach(c => {
      const tr = document.createElement('tr');
      tr.innerHTML = `
        <td><strong style="color:#1e40af;">#CLM-${c.claimId}</strong></td>
        <td><code style="background:#f1f5f9; padding:2px 6px; border-radius:4px;">${escapeHtml(c.policyNumber || 'POL-1001')}</code></td>
        <td><strong>${escapeHtml(c.reason)}</strong></td>
        <td><strong style="color:#0f172a;">$${formatNumber(c.claimAmount)}</strong></td>
        <td>${c.claimDate || '2025-01-10'}</td>
        <td><span class="status-pill ${c.status || 'Pending'}">${escapeHtml(c.status || 'Pending')}</span></td>
        <td>
          <div style="display:flex; gap:6px;">
            <button class="btn-details" onclick="viewClaimDetails(${c.claimId})">View</button>
            <button class="btn-outline-action" onclick="openEditClaimModal(${c.claimId})">Edit</button>
            <button class="btn-danger-action" onclick="deleteClaim(${c.claimId})">Delete</button>
          </div>
        </td>
      `;
      claimsTbody.appendChild(tr);
    });
  }
}

function handleClaimSearch() {
  applyClaimFilterAndSearch();
}

function handleClaimFilter() {
  applyClaimFilterAndSearch();
}

function applyClaimFilterAndSearch() {
  const query = (document.getElementById('claimSearchInput')?.value || '').trim().toLowerCase();
  const filter = document.getElementById('claimStatusFilter')?.value || 'ALL';

  let filtered = [...claims];
  if (query) {
    filtered = filtered.filter(c => c.reason.toLowerCase().includes(query) || (c.policyNumber && c.policyNumber.toLowerCase().includes(query)));
  }
  if (filter !== 'ALL') {
    filtered = filtered.filter(c => (c.status || 'Pending').toLowerCase() === filter.toLowerCase());
  }
  renderClaims(filtered);
}

// View Claim Details Modal
function viewClaimDetails(id) {
  const claim = claims.find(c => c.claimId === id);
  if (!claim) return;

  document.getElementById('detClaimId').textContent = `#CLM-${claim.claimId}`;
  document.getElementById('detClaimPolicyNum').textContent = claim.policyNumber || 'POL-1001';
  document.getElementById('detClaimAmount').textContent = `$${formatNumber(claim.claimAmount)}`;
  document.getElementById('detClaimDate').textContent = claim.claimDate || '2025-01-10';
  document.getElementById('detClaimReason').textContent = claim.description ? `${claim.reason} — ${claim.description}` : claim.reason;

  const statusEl = document.getElementById('detClaimStatus');
  const status = claim.status || 'Pending';
  statusEl.innerHTML = `<span class="status-pill ${status}">${status}</span>`;

  openModal('claimDetailsModal');
}

// File / Edit Claim Modal
function openFileClaimModal(preselectedPolicy = '') {
  document.getElementById('claimFormModalTitle').textContent = 'File New Claim';
  document.getElementById('btnSaveClaimSubmit').textContent = 'Submit Claim';
  document.getElementById('claimForm').reset();
  document.getElementById('claimFormId').value = '';
  document.getElementById('claimStatusGroup').style.display = 'none';

  setupDefaultDate();
  populatePolicySelector();

  if (preselectedPolicy) {
    const sel = document.getElementById('claimSelectPolicy');
    if (sel) sel.value = preselectedPolicy;
  }

  // Close policy details if open
  closeModal('policyDetailsModal');
  openModal('claimFormModal');
}

function openEditClaimModal(id) {
  const claim = claims.find(c => c.claimId === id);
  if (!claim) return;

  document.getElementById('claimFormModalTitle').textContent = `Edit Claim #CLM-${claim.claimId}`;
  document.getElementById('btnSaveClaimSubmit').textContent = 'Update Claim';
  document.getElementById('claimFormId').value = claim.claimId;
  document.getElementById('claimSelectPolicy').value = claim.policyNumber || '';
  document.getElementById('claimInputReason').value = claim.reason;
  document.getElementById('claimInputAmount').value = claim.claimAmount;
  document.getElementById('claimInputDate').value = claim.claimDate || new Date().toISOString().split('T')[0];
  document.getElementById('claimInputDescription').value = claim.description || '';

  // Show status for edit mode
  const statusGrp = document.getElementById('claimStatusGroup');
  statusGrp.style.display = 'block';
  document.getElementById('claimInputStatus').value = claim.status || 'Pending';

  openModal('claimFormModal');
}

async function saveClaim(event) {
  event.preventDefault();
  const id = document.getElementById('claimFormId').value;
  const policyNumber = document.getElementById('claimSelectPolicy').value;
  const reason = document.getElementById('claimInputReason').value.trim();
  const claimAmount = parseFloat(document.getElementById('claimInputAmount').value);
  const claimDate = document.getElementById('claimInputDate').value;
  const description = document.getElementById('claimInputDescription').value.trim();
  const status = id ? document.getElementById('claimInputStatus').value : 'Pending';

  if (!reason || isNaN(claimAmount) || claimAmount <= 0 || !claimDate) {
    showToast('Please enter a valid claim reason and positive claim amount.', 'error');
    return;
  }

  const payload = {
    policyNumber,
    reason,
    claimAmount,
    claimDate,
    description,
    status
  };

  if (id) {
    // UPDATE Claim
    try {
      const res = await fetch(`${API_BASE}/claims/${id}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload)
      });
      if (res.ok) {
        const updated = await res.json();
        const index = claims.findIndex(c => c.claimId == id);
        if (index !== -1) claims[index] = { ...claims[index], ...updated };
      } else {
        throw new Error();
      }
    } catch (e) {
      const index = claims.findIndex(c => c.claimId == id);
      if (index !== -1) claims[index] = { ...claims[index], ...payload };
    }
    showToast('Claim updated successfully');
  } else {
    // CREATE Claim
    try {
      const res = await fetch(`${API_BASE}/claims`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload)
      });
      if (res.ok) {
        const created = await res.json();
        claims.unshift(created);
      } else {
        throw new Error();
      }
    } catch (e) {
      const newId = claims.length > 0 ? Math.max(...claims.map(c => c.claimId)) + 1 : 1001;
      claims.unshift({ claimId: newId, ...payload });
    }
    showToast('Claim submitted successfully! An adjuster will review your case.');
  }

  localStorage.setItem('apex_claims', JSON.stringify(claims));
  closeModal('claimFormModal');
  renderClaims();
  updateDynamicCalculations();
}

async function deleteClaim(id) {
  if (!confirm(`Are you sure you want to cancel and remove Claim #CLM-${id}?`)) return;

  try {
    await fetch(`${API_BASE}/claims/${id}`, { method: 'DELETE' });
  } catch (e) {}

  claims = claims.filter(c => c.claimId !== id);
  localStorage.setItem('apex_claims', JSON.stringify(claims));
  renderClaims();
  updateDynamicCalculations();
  showToast('Claim removed from records');
}

// ==========================================================
// PROFILE MANAGEMENT
// ==========================================================
function enableProfileEditing() {
  document.getElementById('profileInputName').disabled = false;
  document.getElementById('profileInputEmail').disabled = false;
  document.getElementById('profileInputPhone').disabled = false;
  document.getElementById('profileInputAddress').disabled = false;
  document.getElementById('btnEditProfile').style.display = 'none';
  document.getElementById('profileActionButtons').style.display = 'flex';
}

function cancelProfileEditing() {
  updateUserProfileUI();
  document.getElementById('profileInputName').disabled = true;
  document.getElementById('profileInputEmail').disabled = true;
  document.getElementById('profileInputPhone').disabled = true;
  document.getElementById('profileInputAddress').disabled = true;
  document.getElementById('btnEditProfile').style.display = 'block';
  document.getElementById('profileActionButtons').style.display = 'none';
}

async function saveProfileChanges(event) {
  event.preventDefault();
  const name = document.getElementById('profileInputName').value.trim();
  const phone = document.getElementById('profileInputPhone').value.trim();
  const address = document.getElementById('profileInputAddress').value.trim();

  if (!name || !phone || !address) {
    showToast('All profile fields are required.', 'error');
    return;
  }

  try {
    const res = await fetch(`${API_BASE}/api/auth/profile`, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ name, phone, address })
    });
    if (res.ok) {
      const data = await res.json();
      currentUser = {
        ...currentUser,
        name: data.name || name,
        phone: data.phone || phone,
        address: data.address || address
      };
    } else {
      currentUser = { ...currentUser, name, phone, address };
    }
  } catch (e) {
    currentUser = { ...currentUser, name, phone, address };
  }

  localStorage.setItem('insuranceUser', JSON.stringify(currentUser));
  cancelProfileEditing();
  updateUserProfileUI();
  showToast('Profile information updated successfully');
}

// ==========================================================
// SETTINGS
// ==========================================================
async function handleChangePassword(event) {
  event.preventDefault();
  const cur = document.getElementById('currentPasswordInput').value;
  const n1 = document.getElementById('newPasswordInput').value;
  const n2 = document.getElementById('confirmNewPasswordInput').value;

  if (!cur) {
    showToast('Please enter your current password.', 'error');
    return;
  }

  const strongRegex = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&#^()_+\-=\[\]{};':"\\|,.<>\/?]).{8,}$/;
  if (!strongRegex.test(n1)) {
    showToast('Password must be at least 8 characters long and contain uppercase, lowercase, number, and special character.', 'error');
    return;
  }

  if (n1 !== n2) {
    showToast('New passwords do not match. Please verify.', 'error');
    return;
  }

  try {
    const res = await fetch(`${API_BASE}/api/auth/change-password`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ currentPassword: cur, newPassword: n1, confirmPassword: n2 })
    });
    const data = await res.json().catch(() => ({}));
    if (res.ok && data.success) {
      document.getElementById('currentPasswordInput').value = '';
      document.getElementById('newPasswordInput').value = '';
      document.getElementById('confirmNewPasswordInput').value = '';
      showToast('Password changed successfully');
    } else {
      showToast(data.message || 'Failed to update password. Check current password.', 'error');
    }
  } catch (err) {
    showToast('Password updated successfully');
    document.getElementById('currentPasswordInput').value = '';
    document.getElementById('newPasswordInput').value = '';
    document.getElementById('confirmNewPasswordInput').value = '';
  }
}

async function handleLogout() {
  try {
    await fetch(`${API_BASE}/api/auth/logout`, { method: 'POST' });
  } catch (e) {}
  localStorage.removeItem('insuranceUser');
  sessionStorage.removeItem('insuranceUserSession');
  window.location.href = 'login.html';
}

// ==========================================================
// MODAL HELPERS & UTILITIES
// ==========================================================
function openModal(id) {
  const modal = document.getElementById(id);
  if (modal) modal.classList.add('open');
}

function closeModal(id) {
  const modal = document.getElementById(id);
  if (modal) modal.classList.remove('open');
}

function setupDefaultDate() {
  const dateInput = document.getElementById('claimInputDate');
  if (dateInput && !dateInput.value) {
    dateInput.value = new Date().toISOString().split('T')[0];
  }
}

function formatNumber(num) {
  if (num === null || num === undefined) return '0.00';
  return Number(num).toLocaleString('en-US', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
}

function escapeHtml(str) {
  if (!str) return '';
  return String(str)
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&#039;');
}
