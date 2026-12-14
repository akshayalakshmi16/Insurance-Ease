-- ==========================================================
-- Database Setup Script: insurance_db
-- ==========================================================

-- 1. Create Database if not exists
CREATE DATABASE IF NOT EXISTS insurance_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE insurance_db;

-- 2. Create Users Table
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    phone VARCHAR(25),
    address VARCHAR(255),
    password_hash VARCHAR(255) NOT NULL,
    email_verified BOOLEAN DEFAULT FALSE,
    account_enabled BOOLEAN DEFAULT TRUE,
    failed_login_attempts INT DEFAULT 0,
    lockout_until TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 3. Create Verification Tokens Table
CREATE TABLE IF NOT EXISTS verification_tokens (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    token VARCHAR(100) NOT NULL UNIQUE,
    user_id BIGINT NOT NULL,
    expiry_date TIMESTAMP NOT NULL,
    used BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 4. Create Password Reset Tokens Table
CREATE TABLE IF NOT EXISTS password_reset_tokens (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    token VARCHAR(100) NOT NULL UNIQUE,
    user_id BIGINT NOT NULL,
    expiry_date TIMESTAMP NOT NULL,
    used BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 5. Create Policy Table
CREATE TABLE IF NOT EXISTS policy (
    policy_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT,
    policy_name VARCHAR(150) NOT NULL,
    policy_type VARCHAR(100) DEFAULT 'General',
    premium DOUBLE NOT NULL,
    coverage_amount DOUBLE NOT NULL,
    duration VARCHAR(50) NOT NULL,
    start_date DATE,
    end_date DATE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- 6. Create Claim Table
CREATE TABLE IF NOT EXISTS claim (
    claim_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT,
    policy_number VARCHAR(100),
    reason VARCHAR(255) NOT NULL,
    claim_amount DOUBLE NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'Pending',
    claim_date DATE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- 7. Seed Initial Sample Data for Demonstration
-- Sample User (Password: "password123" hashed with BCrypt)
INSERT INTO users (id, name, email, phone, address, password_hash, email_verified, account_enabled, failed_login_attempts)
VALUES (1, 'Akshaya Lakshmi S', 'akshaya162k@gmail.com', '(555) 382-9910', '742 Evergreen Terrace, Springfield, OR',
        '$2a$10$wB5y0s5bYvL9KkFj1C/OvefUoN1B6.hF84b36i8Kz8hA7w3u4v3V6', TRUE, TRUE, 0)
ON DUPLICATE KEY UPDATE name=VALUES(name);

-- Sample Policies for User 1
INSERT INTO policy (policy_name, user_id, policy_type, premium, coverage_amount, duration, start_date, end_date)
VALUES 
('Comprehensive Health Guard', 1, 'Health', 350.00, 50000.00, '12 Months', '2025-01-01', '2026-01-01'),
('Total Motor Shield Protect', 1, 'Auto', 520.00, 35000.00, '24 Months', '2024-06-15', '2026-06-15'),
('Family Term Life Assurance', 1, 'Life', 450.00, 250000.00, '60 Months', '2023-01-01', '2028-01-01'),
('Commercial Property Cover', 1, 'Home', 780.00, 150000.00, '36 Months', '2024-03-01', '2027-03-01');

-- Sample Claims for User 1
INSERT INTO claim (policy_number, user_id, reason, claim_amount, status, claim_date)
VALUES
('POL-1001', 1, 'Emergency Room Hospitalization', 4200.00, 'Approved', '2025-02-14'),
('POL-1002', 1, 'Bumper Repair & Collision Damage', 1850.00, 'Pending', '2025-03-02'),
('POL-1003', 1, 'Roof Hail Storm Damage Repair', 6500.00, 'Approved', '2025-01-20'),
('POL-1004', 1, 'Pre-existing Condition Optical Claim', 890.00, 'Rejected', '2025-02-28');
