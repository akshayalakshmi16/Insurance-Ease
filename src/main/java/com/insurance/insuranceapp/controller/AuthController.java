package com.insurance.insuranceapp.controller;

import com.insurance.insuranceapp.dto.ApiResponse;
import com.insurance.insuranceapp.dto.AuthResponse;
import com.insurance.insuranceapp.dto.ChangePasswordRequest;
import com.insurance.insuranceapp.dto.ForgotPasswordRequest;
import com.insurance.insuranceapp.dto.LoginRequest;
import com.insurance.insuranceapp.dto.ResetPasswordRequest;
import com.insurance.insuranceapp.dto.SignupRequest;
import com.insurance.insuranceapp.dto.UserProfileUpdateRequest;
import com.insurance.insuranceapp.dto.VerifyEmailRequest;
import com.insurance.insuranceapp.model.User;
import com.insurance.insuranceapp.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    @Autowired
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/signup")
    public ResponseEntity<AuthResponse> signup(@Valid @RequestBody SignupRequest request) {
        AuthResponse response = authService.register(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PostMapping("/verify-email")
    public ResponseEntity<ApiResponse> verifyEmail(@Valid @RequestBody VerifyEmailRequest request) {
        ApiResponse response = authService.verifyEmail(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/resend-verification")
    public ResponseEntity<ApiResponse> resendVerification(@Valid @RequestBody ForgotPasswordRequest request) {
        ApiResponse response = authService.resendVerification(request.getEmail());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request, HttpServletRequest httpRequest) {
        AuthResponse response = authService.login(request, httpRequest);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse> logout(HttpServletRequest httpRequest) {
        ApiResponse response = authService.logout(httpRequest);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/me")
    public ResponseEntity<AuthResponse> getCurrentUser(HttpServletRequest httpRequest) {
        User user = authService.getAuthenticatedUser(httpRequest);
        AuthResponse response = new AuthResponse(
            true,
            "Authenticated",
            user.getId(),
            user.getName(),
            user.getEmail(),
            user.getPhone(),
            user.getAddress(),
            user.getEmailVerified()
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        ApiResponse response = authService.forgotPassword(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        ApiResponse response = authService.resetPassword(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/change-password")
    public ResponseEntity<ApiResponse> changePassword(@Valid @RequestBody ChangePasswordRequest request,
                                                      HttpServletRequest httpRequest) {
        User user = authService.getAuthenticatedUser(httpRequest);
        ApiResponse response = authService.changePassword(request, user);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/profile")
    public ResponseEntity<AuthResponse> updateProfile(@Valid @RequestBody UserProfileUpdateRequest request,
                                                      HttpServletRequest httpRequest) {
        User user = authService.getAuthenticatedUser(httpRequest);
        AuthResponse response = authService.updateProfile(request, user);
        return ResponseEntity.ok(response);
    }
}
