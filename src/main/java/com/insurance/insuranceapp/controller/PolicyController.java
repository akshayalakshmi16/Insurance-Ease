package com.insurance.insuranceapp.controller;

import com.insurance.insuranceapp.dto.ApiResponse;
import com.insurance.insuranceapp.model.Policy;
import com.insurance.insuranceapp.model.User;
import com.insurance.insuranceapp.service.AuthService;
import com.insurance.insuranceapp.service.PolicyService;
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
@RequestMapping("/policies")
public class PolicyController {

    private final PolicyService policyService;
    private final AuthService authService;

    @Autowired
    public PolicyController(PolicyService policyService, AuthService authService) {
        this.policyService = policyService;
        this.authService = authService;
    }

    @PostMapping
    public ResponseEntity<Policy> createPolicy(@Valid @RequestBody Policy policy, HttpServletRequest request) {
        User user = authService.getAuthenticatedUser(request);
        Policy created = policyService.createPolicy(policy, user.getId());
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<Policy>> getAllPolicies(
            @RequestParam(required = false) String search,
            HttpServletRequest request) {
        User user = authService.getAuthenticatedUser(request);
        return ResponseEntity.ok(policyService.getUserPolicies(user.getId(), search));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Policy> getPolicyById(@PathVariable Long id, HttpServletRequest request) {
        User user = authService.getAuthenticatedUser(request);
        return ResponseEntity.ok(policyService.getUserPolicyById(id, user.getId()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Policy> updatePolicy(
            @PathVariable Long id,
            @Valid @RequestBody Policy policy,
            HttpServletRequest request) {
        User user = authService.getAuthenticatedUser(request);
        Policy updated = policyService.updateUserPolicy(id, policy, user.getId());
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deletePolicy(@PathVariable Long id, HttpServletRequest request) {
        User user = authService.getAuthenticatedUser(request);
        policyService.deleteUserPolicy(id, user.getId());
        return ResponseEntity.ok(new ApiResponse(true, "Policy with ID " + id + " deleted successfully"));
    }

    @GetMapping("/search")
    public ResponseEntity<List<Policy>> searchPolicies(@RequestParam("keyword") String keyword, HttpServletRequest request) {
        User user = authService.getAuthenticatedUser(request);
        return ResponseEntity.ok(policyService.getUserPolicies(user.getId(), keyword));
    }
}
