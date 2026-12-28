-- ATM Management System - database schema
-- This file is for reference / manual setup.
-- The application runs the same CREATE TABLE statements automatically on startup.

CREATE DATABASE IF NOT EXISTS bankmanagementsystem;
USE bankmanagementsystem;

-- One row per customer account.
-- CRUD: INSERT on signup, SELECT on login/balance, UPDATE on transactions/PIN change, DELETE on account closure.
CREATE TABLE IF NOT EXISTS accounts (
    account_id       INT AUTO_INCREMENT PRIMARY KEY,
    form_no          VARCHAR(20)  NOT NULL,
    full_name        VARCHAR(100) NOT NULL,
    father_name      VARCHAR(100) NOT NULL,
    dob              VARCHAR(20)  NOT NULL,
    gender           VARCHAR(20)  NOT NULL,
    email            VARCHAR(100) NOT NULL,
    marital_status   VARCHAR(20)  NOT NULL,
    address          VARCHAR(200) NOT NULL,
    city             VARCHAR(50)  NOT NULL,
    pincode          VARCHAR(10)  NOT NULL,
    state            VARCHAR(50)  NOT NULL,
    religion         VARCHAR(30),
    category         VARCHAR(30),
    income           VARCHAR(30),
    education        VARCHAR(50),
    occupation       VARCHAR(50),
    pan              VARCHAR(20),
    aadhar           VARCHAR(20),
    senior_citizen   VARCHAR(5),
    existing_account VARCHAR(5),
    account_type     VARCHAR(40)  NOT NULL,
    card_number      VARCHAR(16)  NOT NULL UNIQUE,
    pin_hash         VARCHAR(255) NOT NULL,
    facilities       VARCHAR(255),
    balance          DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    created_at       TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- Transaction history. "type" is DEPOSIT or WITHDRAWAL.
-- Deleting an account automatically deletes its transactions (ON DELETE CASCADE).
CREATE TABLE IF NOT EXISTS transactions (
    transaction_id   INT AUTO_INCREMENT PRIMARY KEY,
    account_id       INT NOT NULL,
    transaction_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    type             VARCHAR(20)  NOT NULL,
    amount           DECIMAL(12,2) NOT NULL,
    balance_after    DECIMAL(12,2) NOT NULL,
    CONSTRAINT fk_transactions_account
        FOREIGN KEY (account_id) REFERENCES accounts(account_id)
        ON DELETE CASCADE
) ENGINE=InnoDB;
