-- Central Shared Database Schema for VoltFix Hyderabad Platform (MySQL 8+)
-- Both admin-portal (port 8081) and user-portal (port 8080) connect to THIS SAME database.
-- Hibernate also auto-creates/updates tables via spring.jpa.hibernate.ddl-auto=update.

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
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Stores SUPER ADMIN, individual HUB_MANAGER (one login per hub), and MECHANIC accounts
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    phone VARCHAR(20) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(25) NOT NULL, -- ADMIN, HUB_MANAGER, MECHANIC
    specialization VARCHAR(120),
    available BOOLEAN NOT NULL DEFAULT TRUE,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    branch_id BIGINT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_users_branch FOREIGN KEY (branch_id) REFERENCES branches(id)
);

-- Global EV repair service catalog and default base rates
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
