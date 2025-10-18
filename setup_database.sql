-- CRM Database Setup Script
-- This script creates the database and tables for the CRM application
-- Run this script in MySQL before running the application

-- Create database
CREATE DATABASE IF NOT EXISTS crm_db;
USE crm_db;

-- Show confirmation
SELECT 'Database crm_db created successfully' AS Status;

-- Note: Tables will be created automatically by the application
-- when DatabaseManager.initializeTables() is called.
-- You can also create them manually using the commands below:

/*
-- Create clients table
CREATE TABLE IF NOT EXISTS clients (
    id INT PRIMARY KEY AUTO_INCREMENT,
    first_name VARCHAR(100),
    last_name VARCHAR(100),
    email VARCHAR(100),
    company_name VARCHAR(200),
    address VARCHAR(300),
    client_status VARCHAR(50),
    hourly_rate DECIMAL(10,2),
    hours_worked DECIMAL(10,2) DEFAULT 0
);

-- Create projects table
CREATE TABLE IF NOT EXISTS projects (
    id INT PRIMARY KEY AUTO_INCREMENT,
    project_name VARCHAR(200),
    status VARCHAR(50),
    start_date DATE,
    end_date DATE,
    total_hours DECIMAL(10,2) DEFAULT 0,
    paid_hours DECIMAL(10,2) DEFAULT 0
);

-- Create invoices table
CREATE TABLE IF NOT EXISTS invoices (
    id INT PRIMARY KEY AUTO_INCREMENT,
    project_id INT,
    status VARCHAR(50),
    start_date DATE,
    end_date DATE,
    worked_hours DECIMAL(10,2) DEFAULT 0,
    FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE
);

-- Create tasks table
CREATE TABLE IF NOT EXISTS tasks (
    id INT PRIMARY KEY AUTO_INCREMENT,
    invoice_id INT,
    title VARCHAR(200),
    start_date DATE,
    end_date DATE,
    expected_hours DECIMAL(10,2) DEFAULT 0,
    worked_hours DECIMAL(10,2) DEFAULT 0,
    FOREIGN KEY (invoice_id) REFERENCES invoices(id) ON DELETE CASCADE
);

-- Create project_clients junction table
CREATE TABLE IF NOT EXISTS project_clients (
    project_id INT,
    client_id INT,
    PRIMARY KEY (project_id, client_id),
    FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE,
    FOREIGN KEY (client_id) REFERENCES clients(id) ON DELETE CASCADE
);
*/
