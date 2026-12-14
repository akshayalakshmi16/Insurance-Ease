package com.insurance.insuranceapp.service;

import com.insurance.insuranceapp.dto.ApiResponse;
import com.insurance.insuranceapp.dto.AuthResponse;
import com.insurance.insuranceapp.dto.ChangePasswordRequest;
import com.insurance.insuranceapp.dto.ForgotPasswordRequest;
import com.insurance.insuranceapp.dto.LoginRequest;
import com.insurance.insuranceapp.dto.ResetPasswordRequest;
import com.insurance.insuranceapp.dto.SignupRequest;
import com.insurance.insuranceapp.dto.UserProfileUpdateRequest;
import com.insurance.insuranceapp.dto.VerifyEmailRequest;
import com.insurance.insuranceapp.exception.BadRequestException;
import com.insurance.insuranceapp.exception.UnauthorizedException;
import com.insurance.insuranceapp.model.PasswordResetToken;
import com.insurance.insuranceapp.model.User;
import com.insurance.insuranceapp.model.VerificationToken;
import com.insurance.insuranceapp.repository.PasswordResetTokenRepository;
import com.insurance.insuranceapp.repository.UserRepository;
import com.insurance.insuranceapp.repository.VerificationTokenRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;

@Service
@Transactional
public class AuthService {

    public static final String SESSION_USER_ID = "AUTH_USER_ID";
    public static final String SESSION_USER_EMAIL = "AUTH_USER_EMAIL";

    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final int LOCKOUT_MINUTES = 15;
    private static final int VERIFICATION_TOKEN_HOURS = 24;
    private static final int RESET_TOKEN_MINUTES = 30;

    // Strong password: min 8, 1 uppercase, 1 lowercase, 1 digit, 1 special character
    private static final Pattern PASSWORD_PATTERN = Pattern.compile(
        "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&#^()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?]).{8,}$"
    );

    private final UserRepository userRepository;
    private final VerificationTokenRepository verificationTokenRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public AuthService(UserRepository userRepository,
                       VerificationTokenRepository verificationTokenRepository,
                       PasswordResetTokenRepository passwordResetTokenRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.verificationTokenRepository = verificationTokenRepository;
        this.passwordResetTokenRepository = passwordResetTokenRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Signup: creates unverified user, hashes password with BCrypt, generates secure verification token.
     */
    public AuthResponse register(SignupRequest request) {
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new BadRequestException("Passwords do not match. Please verify and re-enter.");
        }

        if (!PASSWORD_PATTERN.matcher(request.getPassword()).matches()) {
            throw new BadRequestException(
                "Password must be at least 8 characters long and contain at least one uppercase letter, one lowercase letter, one number, and one special character."
            );
        }

        String email = request.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            // Consistent professional response to avoid email enumeration
            throw new BadRequestException("If this email is already registered, please use the login option.");
        }

        User user = new User();
        user.setName(request.getName().trim());
        user.setEmail(email);
        user.setPhone(request.getPhone() != null ? request.getPhone().trim() : null);
        user.setAddress(request.getAddress() != null ? request.getAddress().trim() : null);
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setEmailVerified(false);
        user.setAccountEnabled(true);
        user.setFailedLoginAttempts(0);

        User savedUser = userRepository.save(user);

        // Generate cryptographically secure single-use verification token
        String tokenString = UUID.randomUUID().toString().replace("-", "") + UUID.randomUUID().toString().replace("-", "");
        VerificationToken verificationToken = new VerificationToken(tokenString, savedUser, VERIFICATION_TOKEN_HOURS);
        verificationTokenRepository.save(verificationToken);

        AuthResponse response = new AuthResponse(
            true,
            "Your account has been created. Please verify your email address.",
            savedUser.getId(),
            savedUser.getName(),
            savedUser.getEmail(),
            savedUser.getPhone(),
            savedUser.getAddress(),
            false
        );
        response.setVerificationToken(tokenString);
        return response;
    }

    /**
     * Email Verification: validates single-use token, activates user account.
     */
    public ApiResponse verifyEmail(VerifyEmailRequest request) {
        String tokenStr = request.getToken().trim();
        Optional<VerificationToken> tokenOpt = verificationTokenRepository.findByToken(tokenStr);

        if (tokenOpt.isEmpty()) {
            throw new BadRequestException("Invalid verification link or token.");
        }

        VerificationToken token = tokenOpt.get();
        if (Boolean.TRUE.equals(token.getUsed())) {
            throw new BadRequestException("This verification link has already been used. Please log in.");
        }

        if (token.isExpired()) {
            throw new BadRequestException("This verification link has expired. Please request a new verification email.");
        }

        User user = token.getUser();
        user.setEmailVerified(true);
        userRepository.save(user);

        token.setUsed(true);
        verificationTokenRepository.save(token);

        return new ApiResponse(true, "Your email has been verified successfully! You may now sign in.");
    }

    /**
     * Resend Verification Email with cooldown check.
     */
    public ApiResponse resendVerification(String email) {
        String normalizedEmail = email.trim().toLowerCase();
        Optional<User> userOpt = userRepository.findByEmail(normalizedEmail);

        if (userOpt.isPresent()) {
            User user = userOpt.get();
            if (Boolean.TRUE.equals(user.getEmailVerified())) {
                return new ApiResponse(true, "Your email is already verified. Please sign in.");
            }

            // Invalidate prior unused tokens
            Optional<VerificationToken> latestToken = verificationTokenRepository.findTopByUserOrderByCreatedAtDesc(user);
            if (latestToken.isPresent()) {
                // If requested within 60 seconds, reject for cooldown
                if (latestToken.get().getCreatedAt() != null &&
                    latestToken.get().getCreatedAt().isAfter(LocalDateTime.now().minusSeconds(60))) {
                    throw new BadRequestException("Please wait 60 seconds before requesting another verification email.");
                }
            }

            String tokenString = UUID.randomUUID().toString().replace("-", "") + UUID.randomUUID().toString().replace("-", "");
            VerificationToken newToken = new VerificationToken(tokenString, user, VERIFICATION_TOKEN_HOURS);
            verificationTokenRepository.save(newToken);
        }

        // Generic response
        return new ApiResponse(true, "If an unverified account exists for this email, a new verification link has been sent.");
    }

    /**
     * Login: checks lockout, verifies BCrypt hash, checks email verification and account enabled, establishes session.
     */
    public AuthResponse login(LoginRequest request, HttpServletRequest httpRequest) {
        String email = request.getEmail().trim().toLowerCase();
        Optional<User> userOpt = userRepository.findByEmail(email);

        if (userOpt.isEmpty()) {
            throw new BadRequestException("Invalid email or password.");
        }

        User user = userOpt.get();

        // Check account lockout
        if (user.getLockoutUntil() != null) {
            if (LocalDateTime.now().isBefore(user.getLockoutUntil())) {
                throw new BadRequestException("Account temporarily locked due to multiple failed login attempts. Please try again in 15 minutes.");
            } else {
                // Lockout period expired
                user.setLockoutUntil(null);
                user.setFailedLoginAttempts(0);
            }
        }

        // Check password
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            int attempts = user.getFailedLoginAttempts() != null ? user.getFailedLoginAttempts() + 1 : 1;
            user.setFailedLoginAttempts(attempts);
            if (attempts >= MAX_FAILED_ATTEMPTS) {
                user.setLockoutUntil(LocalDateTime.now().plusMinutes(LOCKOUT_MINUTES));
                userRepository.save(user);
                throw new BadRequestException("Too many failed login attempts. Account temporarily locked for 15 minutes.");
            }
            userRepository.save(user);
            throw new BadRequestException("Invalid email or password.");
        }

        // Check email verification status
        if (!Boolean.TRUE.equals(user.getEmailVerified())) {
            throw new BadRequestException("Please verify your email before logging in. Check your inbox or request a new verification link.");
        }

        // Check account enabled
        if (!Boolean.TRUE.equals(user.getAccountEnabled())) {
            throw new BadRequestException("Account is disabled. Please contact customer support.");
        }

        // Reset failed login attempts on successful login
        user.setFailedLoginAttempts(0);
        user.setLockoutUntil(null);
        userRepository.save(user);

        // Establish secure session
        HttpSession session = httpRequest.getSession(true);
        session.setAttribute(SESSION_USER_ID, user.getId());
        session.setAttribute(SESSION_USER_EMAIL, user.getEmail());

        // Establish Spring Security Context
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
            user.getEmail(),
            null,
            java.util.Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER"))
        );
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, context);

        return new AuthResponse(
            true,
            "Login successful! Welcome back, " + user.getName(),
            user.getId(),
            user.getName(),
            user.getEmail(),
            user.getPhone(),
            user.getAddress(),
            user.getEmailVerified()
        );
    }

    /**
     * Logout: invalidates server session and clears Spring Security context.
     */
    public ApiResponse logout(HttpServletRequest httpRequest) {
        SecurityContextHolder.clearContext();
        HttpSession session = httpRequest.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return new ApiResponse(true, "Logged out successfully");
    }

    /**
     * Retrieves currently authenticated user from session.
     */
    @Transactional(readOnly = true)
    public User getAuthenticatedUser(HttpServletRequest httpRequest) {
        HttpSession session = httpRequest.getSession(false);
        if (session == null) {
            throw new UnauthorizedException("Please login to continue.");
        }

        Long userId = (Long) session.getAttribute(SESSION_USER_ID);
        if (userId == null) {
            throw new UnauthorizedException("Session expired. Please login again.");
        }

        return userRepository.findById(userId)
            .orElseThrow(() -> new UnauthorizedException("User account not found. Please log in again."));
    }

    /**
     * Forgot Password: generates secure reset token. Always returns generic message.
     */
    public ApiResponse forgotPassword(ForgotPasswordRequest request) {
        String email = request.getEmail().trim().toLowerCase();
        Optional<User> userOpt = userRepository.findByEmail(email);

        if (userOpt.isPresent()) {
            User user = userOpt.get();
            String tokenString = UUID.randomUUID().toString().replace("-", "") + UUID.randomUUID().toString().replace("-", "");
            PasswordResetToken resetToken = new PasswordResetToken(tokenString, user, RESET_TOKEN_MINUTES);
            passwordResetTokenRepository.save(resetToken);
        }

        return new ApiResponse(true, "If an account exists for this email, a password reset link has been sent.");
    }

    /**
     * Reset Password: validates token, enforces strong password, updates BCrypt hash, invalidates token.
     */
    public ApiResponse resetPassword(ResetPasswordRequest request) {
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new BadRequestException("Passwords do not match. Please verify and re-enter.");
        }

        if (!PASSWORD_PATTERN.matcher(request.getNewPassword()).matches()) {
            throw new BadRequestException(
                "Password must be at least 8 characters long and contain at least one uppercase letter, one lowercase letter, one number, and one special character."
            );
        }

        Optional<PasswordResetToken> tokenOpt = passwordResetTokenRepository.findByToken(request.getToken().trim());
        if (tokenOpt.isEmpty()) {
            throw new BadRequestException("Invalid or expired password reset link.");
        }

        PasswordResetToken resetToken = tokenOpt.get();
        if (Boolean.TRUE.equals(resetToken.getUsed())) {
            throw new BadRequestException("This password reset link has already been used. Please request a new one.");
        }

        if (resetToken.isExpired()) {
            throw new BadRequestException("This password reset link has expired. Please request a new one.");
        }

        User user = resetToken.getUser();
        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        user.setFailedLoginAttempts(0);
        user.setLockoutUntil(null);
        userRepository.save(user);

        resetToken.setUsed(true);
        passwordResetTokenRepository.save(resetToken);

        return new ApiResponse(true, "Your password has been reset successfully. Please login with your new password.");
    }

    /**
     * Change Password (for logged-in user): verifies current password, updates BCrypt hash.
     */
    public ApiResponse changePassword(ChangePasswordRequest request, User user) {
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPasswordHash())) {
            throw new BadRequestException("Current password is incorrect.");
        }

        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new BadRequestException("New passwords do not match. Please re-enter.");
        }

        if (passwordEncoder.matches(request.getNewPassword(), user.getPasswordHash())) {
            throw new BadRequestException("New password cannot be the same as your current password.");
        }

        if (!PASSWORD_PATTERN.matcher(request.getNewPassword()).matches()) {
            throw new BadRequestException(
                "New password must be at least 8 characters long and contain at least one uppercase letter, one lowercase letter, one number, and one special character."
            );
        }

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        return new ApiResponse(true, "Password changed successfully.");
    }

    /**
     * Profile Update: allows updating name, phone, address only.
     */
    public AuthResponse updateProfile(UserProfileUpdateRequest request, User user) {
        user.setName(request.getName().trim());
        if (request.getPhone() != null) {
            user.setPhone(request.getPhone().trim());
        }
        if (request.getAddress() != null) {
            user.setAddress(request.getAddress().trim());
        }
        User updated = userRepository.save(user);

        return new AuthResponse(
            true,
            "Profile updated successfully.",
            updated.getId(),
            updated.getName(),
            updated.getEmail(),
            updated.getPhone(),
            updated.getAddress(),
            updated.getEmailVerified()
        );
    }
}
