-- database/data.sql

-- USE insurance_db;

-- Insert Users
INSERT INTO users (name, email, password, role) VALUES 
('Alice Smith', 'alice@example.com', 'pass123', 'POLICYHOLDER'),
('Bob Johnson', 'bob@example.com', 'pass123', 'POLICYHOLDER'),
('Admin User', 'admin@example.com', 'admin_pass', 'ADMIN');

-- Insert Policies
INSERT INTO policies (user_id, policy_name, coverage_amount, premium_amount) VALUES 
(1, 'Health Shield Plus', 500000.00, 15000.00),
(1, 'Accident Cover', 200000.00, 5000.00),
(2, 'Family Health Care', 1000000.00, 25000.00);

-- Insert Claims
INSERT INTO claims (user_id, policy_id, amount, claim_date, status) VALUES 
(1, 1, 45000.00, '2023-10-15', 'Approved'),
(1, 2, 10000.00, '2023-11-01', 'Pending'),
(2, 3, 120000.00, '2023-11-20', 'Rejected');
