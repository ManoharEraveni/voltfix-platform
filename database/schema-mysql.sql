-- Central Shared Database Schema for VoltFix Hyderabad Platform (MySQL 8+)
-- Both admin-portal (port 8081) and user-portal (port 8080) connect to THIS SAME database.
-- Apply this schema before startup; the MySQL profiles validate it and do not mutate production tables.

CREATE DATABASE IF NOT EXISTS voltfix_hyd CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE voltfix_hyd;

CREATE TABLE IF NOT EXISTS branches (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(20) NOT NULL UNIQUE,
    name VARCHAR(120) NOT NULL,
    area VARCHAR(80) NOT NULL,
    address VARCHAR(255) NOT NULL,
    pincode VARCHAR(10) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    whatsapp_number VARCHAR(20) NOT NULL,
    latitude DOUBLE NOT NULL,
    longitude DOUBLE NOT NULL,
    open_hours VARCHAR(60) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    service_catalog_initialized BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Vehicle and power types handled by each hub; a hub may support multiple combinations.
CREATE TABLE IF NOT EXISTS branch_vehicle_types (
    branch_id BIGINT NOT NULL,
    vehicle_type VARCHAR(30) NOT NULL,
    PRIMARY KEY (branch_id, vehicle_type),
    CONSTRAINT fk_branch_vehicle_types_branch FOREIGN KEY (branch_id) REFERENCES branches(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS petrol_bunks (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    address VARCHAR(255) NOT NULL,
    area VARCHAR(80) NOT NULL,
    pincode VARCHAR(10) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    latitude DOUBLE NOT NULL,
    longitude DOUBLE NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Stores SUPER ADMIN, individual HUB_MANAGER (one login per hub), and MECHANIC accounts
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    phone VARCHAR(20) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(25) NOT NULL, -- ADMIN, HUB_MANAGER, MECHANIC, PETROL_BUNK_MEMBER
    specialization VARCHAR(120),
    available BOOLEAN NOT NULL DEFAULT TRUE,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    branch_id BIGINT NULL,
    petrol_bunk_id BIGINT NULL,
    mechanic_location_latitude DOUBLE NULL,
    mechanic_location_longitude DOUBLE NULL,
    mechanic_location_updated_at DATETIME(6) NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_users_branch FOREIGN KEY (branch_id) REFERENCES branches(id),
    CONSTRAINT fk_users_petrol_bunk FOREIGN KEY (petrol_bunk_id) REFERENCES petrol_bunks(id)
);

-- Public customer portal accounts (kept separate from staff and hub logins).
CREATE TABLE IF NOT EXISTS customer_accounts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    contact VARCHAR(160) NOT NULL,
    contact_type VARCHAR(10) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_customer_account_contact UNIQUE (contact)
);

-- One-time, expiring password reset links for staff/admin logins.
CREATE TABLE IF NOT EXISTS password_reset_tokens (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    token_hash VARCHAR(64) NOT NULL UNIQUE,
    account_type VARCHAR(20) NOT NULL,
    account_id BIGINT NOT NULL,
    expires_at DATETIME(6) NOT NULL,
    used_at DATETIME(6) NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    INDEX idx_password_reset_account (account_type, account_id)
);

CREATE TABLE IF NOT EXISTS fuel_emergency_requests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    request_code VARCHAR(40) NOT NULL UNIQUE,
    customer_name VARCHAR(100) NOT NULL,
    customer_phone VARCHAR(20) NOT NULL,
    vehicle_details VARCHAR(120) NULL,
    liters_requested INT NOT NULL,
    area_name VARCHAR(100) NOT NULL,
    address_line VARCHAR(255) NOT NULL,
    latitude DOUBLE NOT NULL,
    longitude DOUBLE NOT NULL,
    status VARCHAR(20) NOT NULL,
    petrol_bunk_id BIGINT NOT NULL,
    assigned_member_id BIGINT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_fuel_request_bunk FOREIGN KEY (petrol_bunk_id) REFERENCES petrol_bunks(id),
    CONSTRAINT fk_fuel_request_member FOREIGN KEY (assigned_member_id) REFERENCES users(id),
    INDEX idx_fuel_request_bunk_status (petrol_bunk_id, status)
);

-- Vehicle repair service catalog and default base rates
CREATE TABLE IF NOT EXISTS repair_services (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(30) NOT NULL UNIQUE,
    name VARCHAR(120) NOT NULL,
    description VARCHAR(500) NOT NULL,
    category VARCHAR(40) NOT NULL,
    vehicle_type VARCHAR(30) NOT NULL,
    base_price DECIMAL(10, 2) NOT NULL,
    estimated_minutes INT NOT NULL,
    warranty_days INT NOT NULL DEFAULT 30,
    doorstep_eligible BOOLEAN NOT NULL DEFAULT TRUE,
    active BOOLEAN NOT NULL DEFAULT TRUE
);

-- Per-hub service offerings & optional custom rate override
-- Lets Admin or each Hub Manager control WHICH services a hub provides and at WHAT price
CREATE TABLE IF NOT EXISTS hub_service_offerings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    branch_id BIGINT NOT NULL,
    service_id BIGINT NOT NULL,
    custom_price DECIMAL(10, 2) NULL,
    available BOOLEAN NOT NULL DEFAULT TRUE,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_hub_service UNIQUE (branch_id, service_id),
    CONSTRAINT fk_hso_branch FOREIGN KEY (branch_id) REFERENCES branches(id) ON DELETE CASCADE,
    CONSTRAINT fk_hso_service FOREIGN KEY (service_id) REFERENCES repair_services(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS bookings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_code VARCHAR(30) NOT NULL UNIQUE,
    customer_name VARCHAR(100) NOT NULL,
    customer_phone VARCHAR(20) NOT NULL,
    customer_email VARCHAR(120),
    vehicle_type VARCHAR(30) NOT NULL,
    vehicle_brand_model VARCHAR(120) NOT NULL,
    registration_number VARCHAR(30),
    service_mode VARCHAR(20) NOT NULL,
    urgency_level VARCHAR(20) NOT NULL DEFAULT 'STANDARD',
    area_name VARCHAR(100) NOT NULL,
    address_line VARCHAR(255) NOT NULL,
    landmark VARCHAR(150),
    latitude DOUBLE,
    longitude DOUBLE,
    customer_tracking_latitude DOUBLE,
    customer_tracking_longitude DOUBLE,
    customer_tracking_updated_at DATETIME(6),
    distance_km DECIMAL(6, 2) NOT NULL DEFAULT 0.00,
    preferred_date DATE NOT NULL,
    preferred_slot VARCHAR(40) NOT NULL,
    issue_notes VARCHAR(600),
    service_subtotal DECIMAL(10, 2) NOT NULL,
    doorstep_charge DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    express_charge DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    extra_parts_charge DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    gst_amount DECIMAL(10, 2) NOT NULL,
    total_amount DECIMAL(10, 2) NOT NULL,
    status VARCHAR(30) NOT NULL,
    payment_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    mechanic_notes VARCHAR(600),
    branch_id BIGINT NOT NULL,
    assigned_mechanic_id BIGINT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_bookings_branch FOREIGN KEY (branch_id) REFERENCES branches(id),
    CONSTRAINT fk_bookings_mechanic FOREIGN KEY (assigned_mechanic_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS booking_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_id BIGINT NOT NULL,
    service_id BIGINT NULL,
    service_name VARCHAR(120) NOT NULL,
    unit_price DECIMAL(10, 2) NOT NULL,
    warranty_days INT NOT NULL DEFAULT 30,
    CONSTRAINT fk_items_booking FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE CASCADE,
    CONSTRAINT fk_items_service FOREIGN KEY (service_id) REFERENCES repair_services(id)
);
