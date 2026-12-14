package com.insurance.insuranceapp;

import com.insurance.insuranceapp.model.Claim;
import com.insurance.insuranceapp.model.Policy;
import com.insurance.insuranceapp.model.User;
import com.insurance.insuranceapp.repository.ClaimRepository;
import com.insurance.insuranceapp.repository.PolicyRepository;
import com.insurance.insuranceapp.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;

@SpringBootApplication
public class InsuranceManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(InsuranceManagementApplication.class, args);
    }

    @Bean
    public CommandLineRunner initData(UserRepository userRepository,
                                     PolicyRepository policyRepository,
                                     ClaimRepository claimRepository,
                                     PasswordEncoder passwordEncoder) {
        return args -> {
            // Seed default user if empty
            User demoUser = null;
            if (userRepository.count() == 0) {
                demoUser = new User();
                demoUser.setName("Akshaya Lakshmi S");
                demoUser.setEmail("akshaya162k@gmail.com");
                demoUser.setPhone("(555) 382-9910");
                demoUser.setAddress("742 Evergreen Terrace, Springfield, OR");
                demoUser.setPasswordHash(passwordEncoder.encode("StrongPassword@123"));
                demoUser.setEmailVerified(true);
                demoUser.setAccountEnabled(true);
                demoUser = userRepository.save(demoUser);
            } else {
                demoUser = userRepository.findAll().get(0);
            }

            Long defaultUserId = demoUser != null ? demoUser.getId() : 1L;

            // Seed default policies if empty
            if (policyRepository.count() == 0) {
                Policy p1 = new Policy(null, "Comprehensive Health Guard", "Health", 350.00, 50000.00, "12 Months", LocalDate.of(2025, 1, 1), LocalDate.of(2026, 1, 1));
                p1.setUserId(defaultUserId);
                policyRepository.save(p1);

                Policy p2 = new Policy(null, "Motor Vehicle Protection Shield", "Auto", 520.00, 35000.00, "24 Months", LocalDate.of(2024, 6, 1), LocalDate.of(2026, 6, 1));
                p2.setUserId(defaultUserId);
                policyRepository.save(p2);

                Policy p3 = new Policy(null, "Family Term Life Assurance", "Life", 450.00, 250000.00, "60 Months", LocalDate.of(2023, 1, 1), LocalDate.of(2028, 1, 1));
                p3.setUserId(defaultUserId);
                policyRepository.save(p3);

                Policy p4 = new Policy(null, "Commercial Property & Fire Cover", "Home", 780.00, 150000.00, "36 Months", LocalDate.of(2024, 3, 1), LocalDate.of(2027, 3, 1));
                p4.setUserId(defaultUserId);
                policyRepository.save(p4);
            }

            // Seed default claims if empty
            if (claimRepository.count() == 0) {
                Claim c1 = new Claim(null, "POL-1001", "Emergency Hospitalization & Care", 3200.00, "Approved", LocalDate.of(2025, 2, 10));
                c1.setUserId(defaultUserId);
                claimRepository.save(c1);

                Claim c2 = new Claim(null, "POL-1002", "Vehicle Collision Rear Bumper Damage", 1450.00, "Pending", LocalDate.of(2025, 3, 1));
                c2.setUserId(defaultUserId);
                claimRepository.save(c2);

                Claim c3 = new Claim(null, "POL-1003", "Property Roof Hail Storm Repair", 5800.00, "Approved", LocalDate.of(2025, 1, 18));
                c3.setUserId(defaultUserId);
                claimRepository.save(c3);

                Claim c4 = new Claim(null, "POL-1004", "Cosmetic Dental Restoration Claim", 620.00, "Rejected", LocalDate.of(2025, 2, 22));
                c4.setUserId(defaultUserId);
                claimRepository.save(c4);
            }
        };
    }
}
