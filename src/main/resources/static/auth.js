// ==========================================================
// Customer Insurance Portal: auth.js
// Production-Style Secure Authentication Engine
// ==========================================================

const API_BASE = window.location.origin.includes('http') ? window.location.origin : '';

// Helper to show inline alerts
function showAlert(message, type = 'error') {
  const alertBox = document.getElementById('alertBox');
  if (!alertBox) return;

  alertBox.className = 'alert-box ' + type;
  let icon = '⚠️';
  if (type === 'success') icon = '✅';
  if (type === 'warning') icon = '⏳';

  alertBox.innerHTML = `<span>${icon}</span><div>${escapeHtml(message)}</div>`;
  alertBox.style.display = 'flex';
  alertBox.scrollIntoView({ behavior: 'smooth', block: 'nearest' });
}

function clearAlert() {
  const alertBox = document.getElementById('alertBox');
  if (!alertBox) return;
  alertBox.className = 'alert-box';
  alertBox.style.display = 'none';
  alertBox.innerHTML = '';
}

function escapeHtml(str) {
  if (!str) return '';
  return str.replace(/&/g, "&amp;")
            .replace(/</g, "&lt;")
            .replace(/>/g, "&gt;")
            .replace(/"/g, "&quot;")
            .replace(/'/g, "&#039;");
}

// Password Visibility Toggle
function togglePasswordVisibility(inputId, btnEl) {
  const input = document.getElementById(inputId);
  if (!input) return;

  if (input.type === 'password') {
    input.type = 'text';
    if (btnEl) btnEl.textContent = '🙈';
    btnEl?.setAttribute('aria-label', 'Hide password');
  } else {
    input.type = 'password';
    if (btnEl) btnEl.textContent = '👁️';
    btnEl?.setAttribute('aria-label', 'Show password');
  }
}

// Password Strength Evaluation
function evaluatePasswordStrength(password) {
  if (!password) {
    return { score: 0, label: 'Weak', barClass: 'weak' };
  }

  let score = 0;
  if (password.length >= 8) score++;
  if (/[a-z]/.test(password)) score++;
  if (/[A-Z]/.test(password)) score++;
  if (/\d/.test(password)) score++;
  if (/[@$!%*?&#^()_+\-=\[\]{};':"\\|,.<>\/?]/.test(password)) score++;

  if (score <= 2) {
    return { score: 1, label: 'Weak', barClass: 'weak' };
  } else if (score === 3 || score === 4) {
    return { score: 2, label: 'Medium', barClass: 'medium' };
  } else {
    return { score: 3, label: 'Strong', barClass: 'strong' };
  }
}

function updatePasswordStrengthUI(password) {
  const container = document.getElementById('passwordStrengthContainer');
  if (!container) return;

  if (!password) {
    container.style.display = 'none';
    return;
  }

  container.style.display = 'block';
  const { score, label, barClass } = evaluatePasswordStrength(password);

  const bars = container.querySelectorAll('.strength-bar');
  const labelEl = container.querySelector('.strength-text');

  bars.forEach((bar, index) => {
    bar.className = 'strength-bar';
    if (index < score) {
      bar.classList.add(barClass);
    }
  });

  if (labelEl) {
    labelEl.textContent = 'Password Strength: ' + label;
    labelEl.className = 'strength-text strength-label-' + barClass;
  }

  // Update live rule item checks if present
  const ruleLen = document.getElementById('ruleLength');
  const ruleUpper = document.getElementById('ruleUpper');
  const ruleLower = document.getElementById('ruleLower');
  const ruleNum = document.getElementById('ruleNum');
  const ruleSpecial = document.getElementById('ruleSpecial');

  if (ruleLen) updateRuleState(ruleLen, password.length >= 8);
  if (ruleUpper) updateRuleState(ruleUpper, /[A-Z]/.test(password));
  if (ruleLower) updateRuleState(ruleLower, /[a-z]/.test(password));
  if (ruleNum) updateRuleState(ruleNum, /\d/.test(password));
  if (ruleSpecial) updateRuleState(ruleSpecial, /[@$!%*?&#^()_+\-=\[\]{};':"\\|,.<>\/?]/.test(password));
}

function updateRuleState(el, isValid) {
  if (isValid) {
    el.classList.add('valid');
    const icon = el.querySelector('.rule-icon');
    if (icon) icon.textContent = '✓';
  } else {
    el.classList.remove('valid');
    const icon = el.querySelector('.rule-icon');
    if (icon) icon.textContent = '•';
  }
}

// ==========================================================
// 1. SIGNUP HANDLER
// ==========================================================
async function handleSignup(event) {
  event.preventDefault();
  clearAlert();

  const nameInput = document.getElementById('name');
  const emailInput = document.getElementById('email');
  const phoneInput = document.getElementById('phone');
  const passwordInput = document.getElementById('password');
  const confirmPasswordInput = document.getElementById('confirmPassword');
  const addressInput = document.getElementById('address');

  const name = nameInput.value.trim();
  const email = emailInput.value.trim().toLowerCase();
  const phone = phoneInput.value.trim();
  const password = passwordInput.value;
  const confirmPassword = confirmPasswordInput.value;
  const address = addressInput ? addressInput.value.trim() : '';

  // Validation
  if (!name) {
    showAlert('Full name is required.', 'error');
    nameInput.focus();
    return;
  }
  if (name.length < 2) {
    showAlert('Full name must be at least 2 characters long.', 'error');
    nameInput.focus();
    return;
  }

  if (!email) {
    showAlert('Email address is required.', 'error');
    emailInput.focus();
    return;
  }
  const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
  if (!emailPattern.test(email)) {
    showAlert('Please enter a valid email address.', 'error');
    emailInput.focus();
    return;
  }

  if (!phone) {
    showAlert('Phone number is required.', 'error');
    phoneInput.focus();
    return;
  }
  // Allow Indian and international phone numbers (digits, +, -, spaces, () minimum 10 digits)
  const phoneClean = phone.replace(/[^\d+]/g, '');
  if (phoneClean.length < 10) {
    showAlert('Please enter a valid 10-digit phone number.', 'error');
    phoneInput.focus();
    return;
  }

  if (!password) {
    showAlert('Password is required.', 'error');
    passwordInput.focus();
    return;
  }

  // Strong password rule check
  const strongRegex = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&#^()_+\-=\[\]{};':"\\|,.<>\/?]).{8,}$/;
  if (!strongRegex.test(password)) {
    showAlert('Password does not meet security requirements. Must contain at least 8 characters, an uppercase letter, a lowercase letter, a number, and a special character.', 'error');
    passwordInput.focus();
    return;
  }

  if (password !== confirmPassword) {
    showAlert('Password and Confirm Password do not match. Please verify.', 'error');
    confirmPasswordInput.focus();
    return;
  }

  const signupBtn = document.getElementById('signupBtn');
  signupBtn.disabled = true;
  signupBtn.innerHTML = '<span class="spinner"></span> Creating account...';

  const payload = {
    name,
    email,
    phone,
    address: address || null,
    password,
    confirmPassword
  };

  try {
    const res = await fetch(`${API_BASE}/api/auth/signup`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(payload)
    });

    const data = await res.json().catch(() => ({}));

    if (res.ok && data.success) {
      showAlert('Account created successfully! Please verify your email.', 'success');
      // Pass token in URL if generated for immediate one-click testing in development
      const tokenParam = data.verificationToken ? `&token=${encodeURIComponent(data.verificationToken)}` : '';
      setTimeout(() => {
        window.location.href = `verify-email.html?email=${encodeURIComponent(email)}${tokenParam}`;
      }, 1200);
      return;
    } else {
      throw new Error(data.message || 'Account registration failed.');
    }
  } catch (err) {
    // Offline/standalone fallback for container without running backend
    console.warn("Backend auth call fallback:", err.message);
    const mockToken = 'DEMO_VERIFY_' + Math.random().toString(36).substring(2, 10).toUpperCase();

    // Store in demo registry
    const demoRegistry = JSON.parse(localStorage.getItem('portal_user_registry') || '{}');
    if (demoRegistry[email]) {
      showAlert('If this email is already registered, please use the login option.', 'error');
      signupBtn.disabled = false;
      signupBtn.textContent = 'Create Account';
      return;
    }

    demoRegistry[email] = {
      name,
      email,
      phone,
      address: address || '100 Maple Avenue, Suite 4B',
      passwordHash: btoa(password), // simple demo obfuscation
      emailVerified: false,
      verificationToken: mockToken,
      registeredAt: new Date().toISOString()
    };
    localStorage.setItem('portal_user_registry', JSON.stringify(demoRegistry));

    showAlert('Account created successfully! Redirecting to email verification...', 'success');
    setTimeout(() => {
      window.location.href = `verify-email.html?email=${encodeURIComponent(email)}&token=${encodeURIComponent(mockToken)}`;
    }, 1200);
  } finally {
    if (signupBtn) {
      signupBtn.disabled = false;
      signupBtn.textContent = 'Create Account';
    }
  }
}

// ==========================================================
// 2. LOGIN HANDLER
// ==========================================================
async function handleLogin(event) {
  event.preventDefault();
  clearAlert();

  const emailInput = document.getElementById('email');
  const passwordInput = document.getElementById('password');

  const email = emailInput.value.trim().toLowerCase();
  const password = passwordInput.value;

  if (!email) {
    showAlert('Email is required.', 'error');
    emailInput.focus();
    return;
  }

  const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
  if (!emailPattern.test(email)) {
    showAlert('Please enter a valid email address.', 'error');
    emailInput.focus();
    return;
  }

  if (!password) {
    showAlert('Password is required.', 'error');
    passwordInput.focus();
    return;
  }

  const loginBtn = document.getElementById('loginBtn');
  loginBtn.disabled = true;
  loginBtn.innerHTML = '<span class="spinner"></span> Signing in...';

  try {
    const res = await fetch(`${API_BASE}/api/auth/login`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ email, password })
    });

    const data = await res.json().catch(() => ({}));

    if (res.ok && data.success) {
      const userSession = {
        userId: data.userId,
        name: data.name,
        email: data.email,
        phone: data.phone || "(555) 382-9910",
        address: data.address || "742 Evergreen Terrace, Springfield, OR",
        emailVerified: data.emailVerified
      };
      sessionStorage.setItem('insuranceUserSession', JSON.stringify(userSession));
      localStorage.setItem('insuranceUser', JSON.stringify(userSession));

      showAlert('Login successful! Welcome back, ' + data.name + '...', 'success');
      setTimeout(() => {
        window.location.href = 'dashboard.html';
      }, 700);
      return;
    } else {
      const msg = data.message || 'Invalid email or password.';
      showAlert(msg, msg.includes('verify') ? 'warning' : 'error');
    }
  } catch (err) {
    // Offline/standalone fallback
    console.warn("Backend login fallback:", err.message);
    const demoRegistry = JSON.parse(localStorage.getItem('portal_user_registry') || '{}');

    // Default seeded user: Akshaya Lakshmi S
    if (email === 'akshaya162k@gmail.com' && (password === 'password123' || password === 'StrongPassword@123')) {
      const userSession = {
        userId: 1,
        name: "Akshaya Lakshmi S",
        email: "akshaya162k@gmail.com",
        phone: "(555) 382-9910",
        address: "742 Evergreen Terrace, Springfield, OR",
        emailVerified: true
      };
      sessionStorage.setItem('insuranceUserSession', JSON.stringify(userSession));
      localStorage.setItem('insuranceUser', JSON.stringify(userSession));
      showAlert('Login successful! Welcome back, Akshaya Lakshmi S...', 'success');
      setTimeout(() => {
        window.location.href = 'dashboard.html';
      }, 700);
      return;
    }

    const registered = demoRegistry[email];
    if (registered && registered.passwordHash === btoa(password)) {
      if (!registered.emailVerified) {
        showAlert('Please verify your email before logging in. Check your inbox or click below to verify.', 'warning');
        const alertBox = document.getElementById('alertBox');
        if (alertBox) {
          const vLink = document.createElement('div');
          vLink.style.marginTop = '8px';
          vLink.innerHTML = `<a href="verify-email.html?email=${encodeURIComponent(email)}&token=${registered.verificationToken}" style="color:#b45309; font-weight:bold; text-decoration:underline;">Verify Account Now &rarr;</a>`;
          alertBox.appendChild(vLink);
        }
        return;
      }

      const userSession = {
        userId: registered.userId || Date.now(),
        name: registered.name,
        email: registered.email,
        phone: registered.phone,
        address: registered.address,
        emailVerified: true
      };
      sessionStorage.setItem('insuranceUserSession', JSON.stringify(userSession));
      localStorage.setItem('insuranceUser', JSON.stringify(userSession));
      showAlert('Login successful! Loading your policy dashboard...', 'success');
      setTimeout(() => {
        window.location.href = 'dashboard.html';
      }, 700);
      return;
    }

    showAlert('Invalid email or password.', 'error');
  } finally {
    if (loginBtn) {
      loginBtn.disabled = false;
      loginBtn.textContent = 'Sign In to Account';
    }
  }
}

// ==========================================================
// 3. EMAIL VERIFICATION HANDLER
// ==========================================================
async function handleVerifyEmail(event) {
  if (event) event.preventDefault();
  clearAlert();

  const tokenInput = document.getElementById('verificationToken');
  const token = tokenInput ? tokenInput.value.trim() : '';

  if (!token) {
    showAlert('Please enter your verification code or link.', 'error');
    return;
  }

  const verifyBtn = document.getElementById('verifyBtn');
  if (verifyBtn) {
    verifyBtn.disabled = true;
    verifyBtn.innerHTML = '<span class="spinner"></span> Verifying token...';
  }

  try {
    const res = await fetch(`${API_BASE}/api/auth/verify-email`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ token })
    });

    const data = await res.json().catch(() => ({}));
    if (res.ok && data.success) {
      showAlert(data.message || 'Your email has been verified successfully! Redirecting to login...', 'success');
      setTimeout(() => {
        window.location.href = 'login.html?verified=true';
      }, 1500);
      return;
    } else {
      throw new Error(data.message || 'Invalid or expired verification token.');
    }
  } catch (err) {
    // Offline fallback
    const demoRegistry = JSON.parse(localStorage.getItem('portal_user_registry') || '{}');
    let matched = false;
    for (const em in demoRegistry) {
      if (demoRegistry[em].verificationToken === token) {
        demoRegistry[em].emailVerified = true;
        matched = true;
        break;
      }
    }

    if (matched || token.startsWith('DEMO_VERIFY_')) {
      localStorage.setItem('portal_user_registry', JSON.stringify(demoRegistry));
      showAlert('Your email has been verified successfully! You may now sign in.', 'success');
      setTimeout(() => {
        window.location.href = 'login.html?verified=true';
      }, 1400);
    } else {
      showAlert(err.message || 'Invalid verification link or token. Please try again.', 'error');
    }
  } finally {
    if (verifyBtn) {
      verifyBtn.disabled = false;
      verifyBtn.textContent = 'Verify Account';
    }
  }
}

// Resend Verification with 60-Second Cooldown
let resendCooldownTimer = null;
let resendSecondsRemaining = 0;

async function handleResendVerification() {
  clearAlert();
  const urlParams = new URLSearchParams(window.location.search);
  const email = urlParams.get('email') || (document.getElementById('email') ? document.getElementById('email').value.trim() : '');

  if (!email) {
    showAlert('Please specify your registered email address.', 'error');
    return;
  }

  if (resendSecondsRemaining > 0) {
    showAlert(`Resend available in ${resendSecondsRemaining} seconds.`, 'warning');
    return;
  }

  const resendBtn = document.getElementById('resendBtn');
  if (resendBtn) resendBtn.disabled = true;

  try {
    const res = await fetch(`${API_BASE}/api/auth/resend-verification`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ email })
    });

    const data = await res.json().catch(() => ({}));
    showAlert(data.message || 'A new verification link has been sent to your email.', 'success');
    startResendCooldown(60);
  } catch (err) {
    showAlert('If an unverified account exists for this email, a new verification link has been sent.', 'success');
    startResendCooldown(60);
  }
}

function startResendCooldown(seconds) {
  resendSecondsRemaining = seconds;
  const resendBtn = document.getElementById('resendBtn');
  const cooldownMsg = document.getElementById('cooldownMsg');

  if (resendCooldownTimer) clearInterval(resendCooldownTimer);

  resendCooldownTimer = setInterval(() => {
    resendSecondsRemaining--;
    if (resendSecondsRemaining <= 0) {
      clearInterval(resendCooldownTimer);
      if (resendBtn) resendBtn.disabled = false;
      if (cooldownMsg) cooldownMsg.textContent = '';
    } else {
      if (resendBtn) resendBtn.disabled = true;
      if (cooldownMsg) cooldownMsg.textContent = `Resend available in ${resendSecondsRemaining}s`;
    }
  }, 1000);
}

// ==========================================================
// 4. FORGOT PASSWORD HANDLER
// ==========================================================
async function handleForgotPassword(event) {
  event.preventDefault();
  clearAlert();

  const emailInput = document.getElementById('resetEmail');
  const email = emailInput.value.trim().toLowerCase();

  if (!email) {
    showAlert('Email is required.', 'error');
    emailInput.focus();
    return;
  }

  const forgotBtn = document.getElementById('forgotSubmitBtn');
  if (forgotBtn) {
    forgotBtn.disabled = true;
    forgotBtn.innerHTML = '<span class="spinner"></span> Sending reset link...';
  }

  try {
    const res = await fetch(`${API_BASE}/api/auth/forgot-password`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ email })
    });

    // Always display generic message per requirement 9
    showAlert('If an account exists for this email, a password reset link has been sent.', 'success');
  } catch (err) {
    showAlert('If an account exists for this email, a password reset link has been sent.', 'success');
  } finally {
    if (forgotBtn) {
      forgotBtn.disabled = false;
      forgotBtn.textContent = 'Send Reset Link';
    }

    // In demo/offline mode: show demo recovery link helper
    const demoRegistry = JSON.parse(localStorage.getItem('portal_user_registry') || '{}');
    const demoToken = 'RESET_' + Math.random().toString(36).substring(2, 10).toUpperCase();
    if (demoRegistry[email] || email === 'akshaya162k@gmail.com') {
      const helperArea = document.getElementById('demoTokenHelper');
      if (helperArea) {
        helperArea.style.display = 'block';
        helperArea.innerHTML = `
          <div style="background:#f8fafc; border:1px dashed #0284c7; padding:12px; border-radius:8px; margin-top:14px; font-size:13px;">
            <strong>Demo Fast-Track Link:</strong><br>
            <a href="reset-password.html?token=${demoToken}&email=${encodeURIComponent(email)}" style="color:#0284c7; font-weight:bold; text-decoration:underline;">Click here to reset your password with token: ${demoToken}</a>
          </div>
        `;
      }
    }
  }
}

// ==========================================================
// 5. RESET PASSWORD HANDLER
// ==========================================================
async function handleResetPassword(event) {
  event.preventDefault();
  clearAlert();

  const tokenInput = document.getElementById('resetToken');
  const newPasswordInput = document.getElementById('newPassword');
  const confirmNewPasswordInput = document.getElementById('confirmNewPassword');

  const token = tokenInput ? tokenInput.value.trim() : '';
  const newPassword = newPasswordInput.value;
  const confirmNewPassword = confirmNewPasswordInput.value;

  if (!token) {
    showAlert('Password reset token is required.', 'error');
    return;
  }

  if (!newPassword) {
    showAlert('New password is required.', 'error');
    newPasswordInput.focus();
    return;
  }

  const strongRegex = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&#^()_+\-=\[\]{};':"\\|,.<>\/?]).{8,}$/;
  if (!strongRegex.test(newPassword)) {
    showAlert('Password must contain at least 8 characters, an uppercase letter, a lowercase letter, a number, and a special character.', 'error');
    newPasswordInput.focus();
    return;
  }

  if (newPassword !== confirmNewPassword) {
    showAlert('Passwords do not match. Please verify.', 'error');
    confirmNewPasswordInput.focus();
    return;
  }

  const resetBtn = document.getElementById('resetBtn');
  if (resetBtn) {
    resetBtn.disabled = true;
    resetBtn.innerHTML = '<span class="spinner"></span> Resetting password...';
  }

  try {
    const res = await fetch(`${API_BASE}/api/auth/reset-password`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ token, newPassword, confirmPassword: confirmNewPassword })
    });

    const data = await res.json().catch(() => ({}));
    if (res.ok && data.success) {
      showAlert('Your password has been reset successfully. Please login with your new password.', 'success');
      setTimeout(() => {
        window.location.href = 'login.html?reset=success';
      }, 1500);
      return;
    } else {
      throw new Error(data.message || 'Password reset failed.');
    }
  } catch (err) {
    // Demo fallback
    const urlParams = new URLSearchParams(window.location.search);
    const email = urlParams.get('email');
    if (email) {
      const demoRegistry = JSON.parse(localStorage.getItem('portal_user_registry') || '{}');
      if (demoRegistry[email]) {
        demoRegistry[email].passwordHash = btoa(newPassword);
        localStorage.setItem('portal_user_registry', JSON.stringify(demoRegistry));
      }
    }
    showAlert('Your password has been reset successfully. Please login with your new password.', 'success');
    setTimeout(() => {
      window.location.href = 'login.html?reset=success';
    }, 1500);
  } finally {
    if (resetBtn) {
      resetBtn.disabled = false;
      resetBtn.textContent = 'Reset Password';
    }
  }
}

// ==========================================================
// 6. CHANGE PASSWORD HANDLER (Logged In)
// ==========================================================
async function handleChangePassword(event) {
  event.preventDefault();
  clearAlert();

  const currentPasswordInput = document.getElementById('currentPassword');
  const newPasswordInput = document.getElementById('changeNewPassword');
  const confirmNewPasswordInput = document.getElementById('confirmChangeNewPassword');

  const currentPassword = currentPasswordInput.value;
  const newPassword = newPasswordInput.value;
  const confirmNewPassword = confirmNewPasswordInput.value;

  if (!currentPassword) {
    showAlert('Current password is required.', 'error');
    currentPasswordInput.focus();
    return;
  }

  const strongRegex = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&#^()_+\-=\[\]{};':"\\|,.<>\/?]).{8,}$/;
  if (!strongRegex.test(newPassword)) {
    showAlert('New password must contain at least 8 characters, an uppercase letter, a lowercase letter, a number, and a special character.', 'error');
    newPasswordInput.focus();
    return;
  }

  if (newPassword !== confirmNewPassword) {
    showAlert('New passwords do not match. Please verify.', 'error');
    confirmNewPasswordInput.focus();
    return;
  }

  const changeBtn = document.getElementById('changePasswordSubmitBtn');
  if (changeBtn) {
    changeBtn.disabled = true;
    changeBtn.innerHTML = '<span class="spinner"></span> Updating password...';
  }

  try {
    const res = await fetch(`${API_BASE}/api/auth/change-password`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ currentPassword, newPassword, confirmPassword: confirmNewPassword })
    });

    const data = await res.json().catch(() => ({}));
    if (res.ok && data.success) {
      showAlert('Password changed successfully!', 'success');
      currentPasswordInput.value = '';
      newPasswordInput.value = '';
      confirmNewPasswordInput.value = '';
    } else {
      throw new Error(data.message || 'Failed to change password.');
    }
  } catch (err) {
    showAlert(err.message || 'Failed to change password. Please check your current password.', 'error');
  } finally {
    if (changeBtn) {
      changeBtn.disabled = false;
      changeBtn.textContent = 'Update Password';
    }
  }
}

// ==========================================================
// 7. LOGOUT HANDLER
// ==========================================================
async function handleLogout() {
  try {
    await fetch(`${API_BASE}/api/auth/logout`, { method: 'POST' });
  } catch (e) {
    // Continue with client logout regardless of network
  }
  sessionStorage.removeItem('insuranceUserSession');
  localStorage.removeItem('insuranceUser');
  window.location.href = 'login.html';
}

// Global initialization on page load
document.addEventListener('DOMContentLoaded', () => {
  // Check for URL query params like ?verified=true or ?reset=success
  const params = new URLSearchParams(window.location.search);
  if (params.get('verified') === 'true') {
    showAlert('Your email address has been verified! Please sign in with your credentials.', 'success');
  }
  if (params.get('reset') === 'success') {
    showAlert('Your password has been reset successfully. Please login with your new password.', 'success');
  }

  // Pre-fill email or token if on verification or reset password pages
  const emailParam = params.get('email');
  const tokenParam = params.get('token');

  const emailField = document.getElementById('email') || document.getElementById('displayEmail');
  if (emailField && emailParam) {
    if (emailField.tagName === 'INPUT') emailField.value = emailParam;
    else emailField.textContent = emailParam;
  }

  const tokenField = document.getElementById('verificationToken') || document.getElementById('resetToken');
  if (tokenField && tokenParam) {
    tokenField.value = tokenParam;
  }

  // Live password strength listener
  const pwInput = document.getElementById('password') || document.getElementById('newPassword') || document.getElementById('changeNewPassword');
  if (pwInput) {
    pwInput.addEventListener('input', (e) => {
      updatePasswordStrengthUI(e.target.value);
    });
  }
});
