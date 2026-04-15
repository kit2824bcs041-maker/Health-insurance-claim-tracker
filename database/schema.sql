-- database/schema.sql

-- CREATE DATABASE IF NOT EXISTS insurance_db;
-- USE insurance_db;

-- Users Table
CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role ENUM('POLICYHOLDER', 'ADMIN') DEFAULT 'POLICYHOLDER'
);

-- Policies Table
CREATE TABLE IF NOT EXISTS policies (
    policy_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT,
    policy_name VARCHAR(100) NOT NULL,
    coverage_amount DECIMAL(15, 2) NOT NULL,
    premium_amount DECIMAL(10, 2) NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- Claims Table
CREATE TABLE IF NOT EXISTS claims (
    claim_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT,
    policy_id INT,
    amount DECIMAL(15, 2) NOT NULL,
    claim_date DATE NOT NULL,
    status ENUM('Pending', 'Approved', 'Rejected') DEFAULT 'Pending',
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (policy_id) REFERENCES policies(policy_id) ON DELETE CASCADE
);

-- Creating Indexes on important fields for efficient query execution
CREATE INDEX IF NOT EXISTS idx_user_id ON claims(user_id);
CREATE INDEX IF NOT EXISTS idx_policy_id ON claims(policy_id);
CREATE INDEX IF NOT EXISTS idx_status ON claims(status);
