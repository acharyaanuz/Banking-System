-- Banking System Database Initialization
-- Run: mysql -u root -pNisch@l!pcps5555 < init_db.sql

CREATE DATABASE IF NOT EXISTS BANKINGDB;
USE BANKINGDB;

-- Users table (base for all)
CREATE TABLE users (
  id INT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(100) UNIQUE NOT NULL,
  password_hash VARCHAR(255) NOT NULL,
  role ENUM('CUSTOMER', 'STAFF', 'ADMIN') NOT NULL,
  display_name VARCHAR(255) NOT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Customers table
CREATE TABLE customers (
  id INT PRIMARY KEY,
  first_name VARCHAR(100) NOT NULL,
  last_name VARCHAR(100) NOT NULL,
  phone VARCHAR(20) NOT NULL,
  email VARCHAR(255) UNIQUE NOT NULL,
  address TEXT,
  date_of_birth DATE,
  primary_account_number VARCHAR(20),
  FOREIGN KEY (id) REFERENCES users(id)
);

-- Staff table  
CREATE TABLE staff (
  id INT PRIMARY KEY,
  name VARCHAR(255) NOT NULL,
  department VARCHAR(100),
  role VARCHAR(100),
  username VARCHAR(100),
  password VARCHAR(255),
  open_date DATE,
  FOREIGN KEY (id) REFERENCES users(id)
);

-- Accounts table
CREATE TABLE accounts (
  account_number VARCHAR(20) PRIMARY KEY,
  customer_id INT NOT NULL,
  balance DECIMAL(15,2) DEFAULT 0.00,
  account_type ENUM('SAVINGS', 'CHECKING') DEFAULT 'SAVINGS',
  status ENUM('ACTIVE', 'INACTIVE') DEFAULT 'ACTIVE',
  interest_rate DECIMAL(5,4) DEFAULT 0.01,
  created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (customer_id) REFERENCES customers(id)
);

-- Transactions table
CREATE TABLE transactions (
  transaction_id INT AUTO_INCREMENT PRIMARY KEY,
  account_number VARCHAR(20) NOT NULL,
  transaction_type ENUM('DEPOSIT', 'WITHDRAWAL', 'TRANSFER') NOT NULL,
  amount DECIMAL(15,2) NOT NULL,
  description VARCHAR(255),
  status ENUM('SUCCESS', 'FAILED') DEFAULT 'SUCCESS',
  transaction_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (account_number) REFERENCES accounts(account_number)
);

-- Sample Admin
INSERT INTO users (username, password_hash, role, display_name) VALUES ('admin', '$2a$10$somehashadmin', 'ADMIN', 'Admin User');
INSERT INTO staff (id, name, department, role, username, password, open_date) VALUES (1, 'Admin User', 'IT', 'Administrator', 'admin', '$2a$10$somehashadmin', '2024-01-01');

-- Sample Staff
INSERT INTO users (username, password_hash, role, display_name) VALUES ('staff', '$2a$10$somehashstaff', 'STAFF', 'Staff User');
INSERT INTO staff (id, name, department, role, username, password, open_date) VALUES (2, 'Staff User', 'Operations', 'Officer', 'staff', '$2a$10$somehashstaff', '2024-01-01');

-- Sample Customer
INSERT INTO users (username, password_hash, role, display_name) VALUES ('customer@test.com', '$2a$10$somehashcustomer', 'CUSTOMER', 'John Doe');
INSERT INTO customers (id, first_name, last_name, phone, email, address, date_of_birth, primary_account_number) VALUES (3, 'John', 'Doe', '1234567890', 'customer@test.com', '123 Main St', '1990-01-01', 'ACC001');

INSERT INTO accounts (account_number, customer_id, balance, account_type) VALUES ('ACC001', 3, 10000.00, 'SAVINGS');

-- Sample Transactions
INSERT INTO transactions (account_number, transaction_type, amount, description) VALUES 
('ACC001', 'DEPOSIT', 5000.00, 'Initial deposit'),
('ACC001', 'WITHDRAWAL', 1000.00, 'ATM withdrawal');
