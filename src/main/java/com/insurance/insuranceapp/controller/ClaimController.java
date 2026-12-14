package com.insurance.insuranceapp.controller;

import com.insurance.insuranceapp.dto.ApiResponse;
import com.insurance.insuranceapp.dto.DashboardStats;
import com.insurance.insuranceapp.model.Claim;
import com.insurance.insuranceapp.model.User;
import com.insurance.insuranceapp.service.AuthService;
import com.insurance.insuranceapp.service.ClaimService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/claims")
public class ClaimController {

    private final ClaimService claimService;
    private final AuthService authService;

    @Autowired
    public ClaimController(ClaimService claimService, AuthService authService) {
        this.claimService = claimService;
        this.authService = authService;
    }

    @PostMapping
    public ResponseEntity<Claim> createClaim(@Valid @RequestBody Claim claim, HttpServletRequest request) {
        User user = authService.getAuthenticatedUser(request);
        Claim created = claimService.createClaim(claim, user.getId());
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<Claim>> getAllClaims(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            HttpServletRequest request) {
        User user = authService.getAuthenticatedUser(request);
        return ResponseEntity.ok(claimService.getUserClaims(user.getId(), search, status));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Claim> getClaimById(@PathVariable Long id, HttpServletRequest request) {
        User user = authService.getAuthenticatedUser(request);
        return ResponseEntity.ok(claimService.getUserClaimById(id, user.getId()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Claim> updateClaim(
            @PathVariable Long id,
            @Valid @RequestBody Claim claim,
            HttpServletRequest request) {
        User user = authService.getAuthenticatedUser(request);
        Claim updated = claimService.updateUserClaim(id, claim, user.getId());
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteClaim(@PathVariable Long id, HttpServletRequest request) {
        User user = authService.getAuthenticatedUser(request);
        claimService.deleteUserClaim(id, user.getId());
        return ResponseEntity.ok(new ApiResponse(true, "Claim with ID " + id + " deleted successfully"));
    }

    @GetMapping("/search")
    public ResponseEntity<List<Claim>> searchClaims(@RequestParam("keyword") String keyword, HttpServletRequest request) {
        User user = authService.getAuthenticatedUser(request);
        return ResponseEntity.ok(claimService.getUserClaims(user.getId(), keyword, null));
    }

    @GetMapping("/filter")
    public ResponseEntity<List<Claim>> filterClaims(@RequestParam("status") String status, HttpServletRequest request) {
        User user = authService.getAuthenticatedUser(request);
        return ResponseEntity.ok(claimService.getUserClaims(user.getId(), null, status));
    }

    @GetMapping("/stats")
    public ResponseEntity<DashboardStats> getStats(HttpServletRequest request) {
        User user = authService.getAuthenticatedUser(request);
        return ResponseEntity.ok(claimService.getUserDashboardStats(user.getId()));
    }
}
