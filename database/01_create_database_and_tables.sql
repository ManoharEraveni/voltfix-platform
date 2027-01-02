-- =============================================================================
-- VoltFix Hyderabad — Complete Standalone MySQL 8+ Database Schema
-- File: database/01_create_database_and_tables.sql
--
-- Covers:
--   1. branches              -> All Hyderabad EV Repair Hubs
--   2. users                 -> Super Admin, Dedicated Hub Logins & Mechanics
--   3. repair_services       -> Global EV Repair Services & Default Rates
--   4. hub_service_offerings -> Per-Hub Services, Availability & Custom Rate Overrides
--   5. bookings              -> Customer Bookings & Distance/GST Price Breakdown
--   6. booking_items         -> Itemized Service Price Snapshot per Booking
--   7. Views                 -> v_hub_effective_rates, v_hub_booking_summary
--
-- How to run in MySQL Workbench:
--   File -> Open SQL Script -> select this file -> click Execute (⚡)
-- =============================================================================

CREATE DATABASE IF NOT EXISTS voltfix_hyd
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE voltfix_hyd;

-- -----------------------------------------------------------------------------
-- 1. BRANCHES (Hyderabad EV Repair Hubs)
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS branches (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    code            VARCHAR(20)    NOT NULL UNIQUE,
    name            VARCHAR(120)   NOT NULL,
    area            VARCHAR(80)    NOT NULL,
    address         VARCHAR(255)   NOT NULL,
    pincode         VARCHAR(10)    NOT NULL,
    phone           VARCHAR(20)    NOT NULL,
    whatsapp_number VARCHAR(20)    NOT NULL,
    latitude        DOUBLE         NOT NULL,
    longitude       DOUBLE         NOT NULL,
    open_hours      VARCHAR(60)    NOT NULL DEFAULT '8:00 AM - 9:00 PM',
    active          BOOLEAN        NOT NULL DEFAULT TRUE,
    service_catalog_initialized BOOLEAN NOT NULL DEFAULT FALSE,
    created_at      TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_branches_active (active),
    INDEX idx_branches_area (area)
) ENGINE=InnoDB;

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
) ENGINE=InnoDB;

-- -----------------------------------------------------------------------------
-- 2. USERS (Super Admin, Dedicated Hub Manager Logins & Field Mechanics)
--    Each hub has its own row with role = 'HUB_MANAGER' and branch_id set.
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS users (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name       VARCHAR(100)   NOT NULL,
    email           VARCHAR(120)   NOT NULL UNIQUE,
    phone           VARCHAR(20)    NOT NULL,
    password_hash   VARCHAR(255)   NOT NULL,
    role            VARCHAR(25)    NOT NULL,
    specialization  VARCHAR(120)   NULL,
    available       BOOLEAN        NOT NULL DEFAULT TRUE,
    active          BOOLEAN        NOT NULL DEFAULT TRUE,
    branch_id       BIGINT         NULL,
    petrol_bunk_id  BIGINT         NULL,
    created_at      TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_users_role CHECK (role IN ('ADMIN', 'HUB_MANAGER', 'MECHANIC', 'PETROL_BUNK_MEMBER')),
    CONSTRAINT fk_users_branch FOREIGN KEY (branch_id) REFERENCES branches(id)
        ON UPDATE CASCADE ON DELETE SET NULL,
    CONSTRAINT fk_users_petrol_bunk FOREIGN KEY (petrol_bunk_id) REFERENCES petrol_bunks(id)
        ON UPDATE CASCADE ON DELETE SET NULL,
    INDEX idx_users_role_branch (role, branch_id),
    INDEX idx_users_active (active)
) ENGINE=InnoDB;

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
) ENGINE=InnoDB;

-- -----------------------------------------------------------------------------
-- 3. REPAIR_SERVICES (Global Catalog & Default Repair Rates)
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS repair_services (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    code              VARCHAR(30)    NOT NULL UNIQUE,
    name              VARCHAR(120)   NOT NULL,
    description       VARCHAR(500)   NOT NULL,
    category          VARCHAR(40)    NOT NULL,
    vehicle_type      VARCHAR(30)    NOT NULL,
    base_price        DECIMAL(10, 2) NOT NULL,
    estimated_minutes INT            NOT NULL,
    warranty_days     INT            NOT NULL DEFAULT 30,
    doorstep_eligible BOOLEAN        NOT NULL DEFAULT TRUE,
    active            BOOLEAN        NOT NULL DEFAULT TRUE,
    CONSTRAINT chk_service_price CHECK (base_price >= 0),
    CONSTRAINT chk_service_minutes CHECK (estimated_minutes >= 10),
    CONSTRAINT chk_service_vehicle CHECK (vehicle_type IN ('EV_SCOOTER', 'EV_BIKE', 'EV_AUTO', 'EV_CAR')),
    CONSTRAINT chk_service_category CHECK (category IN ('BATTERY', 'MOTOR_CONTROLLER', 'CHARGING', 'GENERAL_SERVICE', 'BRAKES_TYRES', 'EMERGENCY')),
    INDEX idx_services_filter (active, vehicle_type, category)
) ENGINE=InnoDB;

-- -----------------------------------------------------------------------------
-- 4. HUB_SERVICE_OFFERINGS (Per-Hub Service Availability & Custom Rate Override)
--    If custom_price is NULL, the global repair_services.base_price applies.
--    If available = FALSE, the service is hidden/blocked for that hub.
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS hub_service_offerings (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    branch_id    BIGINT         NOT NULL,
    service_id   BIGINT         NOT NULL,
    custom_price DECIMAL(10, 2) NULL,
    available    BOOLEAN        NOT NULL DEFAULT TRUE,
    updated_at   TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT chk_hso_price CHECK (custom_price IS NULL OR custom_price >= 0),
    CONSTRAINT uk_hub_service UNIQUE (branch_id, service_id),
    CONSTRAINT fk_hso_branch FOREIGN KEY (branch_id) REFERENCES branches(id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_hso_service FOREIGN KEY (service_id) REFERENCES repair_services(id)
        ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB;

-- -----------------------------------------------------------------------------
-- 5. BOOKINGS (Customer Doorstep or Hub Drop-In EV Repair Bookings)
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS bookings (
    id                   BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_code         VARCHAR(30)    NOT NULL UNIQUE,
    customer_name        VARCHAR(100)   NOT NULL,
    customer_phone       VARCHAR(20)    NOT NULL,
    customer_email       VARCHAR(120)   NULL,
    vehicle_type         VARCHAR(30)    NOT NULL,
    vehicle_brand_model  VARCHAR(120)   NOT NULL,
    registration_number  VARCHAR(30)    NULL,
    service_mode         VARCHAR(20)    NOT NULL,
    urgency_level        VARCHAR(20)    NOT NULL DEFAULT 'STANDARD',
    area_name            VARCHAR(100)   NOT NULL,
    address_line         VARCHAR(255)   NOT NULL,
    landmark             VARCHAR(150)   NULL,
    latitude             DOUBLE         NULL,
    longitude            DOUBLE         NULL,
    customer_tracking_latitude DOUBLE    NULL,
    customer_tracking_longitude DOUBLE   NULL,
    customer_tracking_updated_at DATETIME(6) NULL,
    distance_km          DECIMAL(6, 2)  NOT NULL DEFAULT 0.00,
    preferred_date       DATE           NOT NULL,
    preferred_slot       VARCHAR(40)    NOT NULL,
    issue_notes          VARCHAR(600)   NULL,
    service_subtotal     DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    doorstep_charge      DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    express_charge       DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    extra_parts_charge   DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    gst_amount           DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    total_amount         DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    status               VARCHAR(30)    NOT NULL DEFAULT 'PENDING',
    payment_status       VARCHAR(20)    NOT NULL DEFAULT 'PENDING',
    mechanic_notes       VARCHAR(600)   NULL,
    branch_id            BIGINT         NOT NULL,
    assigned_mechanic_id BIGINT         NULL,
    created_at           TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at           TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT chk_booking_mode CHECK (service_mode IN ('DOORSTEP', 'BRANCH')),
    CONSTRAINT chk_booking_urgency CHECK (urgency_level IN ('STANDARD', 'EXPRESS')),
    CONSTRAINT chk_booking_status CHECK (status IN ('PENDING', 'CONFIRMED', 'MECHANIC_ASSIGNED', 'EN_ROUTE', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED')),
    CONSTRAINT chk_booking_payment CHECK (payment_status IN ('PENDING', 'PAID')),
    CONSTRAINT fk_bookings_branch FOREIGN KEY (branch_id) REFERENCES branches(id)
        ON UPDATE CASCADE,
    CONSTRAINT fk_bookings_mechanic FOREIGN KEY (assigned_mechanic_id) REFERENCES users(id)
        ON UPDATE CASCADE ON DELETE SET NULL,
    INDEX idx_bookings_track (booking_code, customer_phone),
    INDEX idx_bookings_branch_status (branch_id, status),
    INDEX idx_bookings_mechanic (assigned_mechanic_id),
    INDEX idx_bookings_created (created_at DESC)
) ENGINE=InnoDB;

-- -----------------------------------------------------------------------------
-- 6. BOOKING_ITEMS (Price Snapshot per Booked Service)
--    Stores exact unit_price charged at booking time so later rate changes
--    never alter historical invoices.
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS booking_items (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_id    BIGINT         NOT NULL,
    service_id    BIGINT         NULL,
    service_name  VARCHAR(120)   NOT NULL,
    unit_price    DECIMAL(10, 2) NOT NULL,
    warranty_days INT            NOT NULL DEFAULT 30,
    CONSTRAINT fk_items_booking FOREIGN KEY (booking_id) REFERENCES bookings(id)
        ON DELETE CASCADE,
    CONSTRAINT fk_items_service FOREIGN KEY (service_id) REFERENCES repair_services(id)
        ON DELETE SET NULL,
    INDEX idx_items_booking (booking_id)
) ENGINE=InnoDB;

-- -----------------------------------------------------------------------------
-- 7. REPORTING VIEWS (Live Effective Rates & Per-Hub Revenue Summary)
-- -----------------------------------------------------------------------------
CREATE OR REPLACE VIEW v_hub_effective_rates AS
SELECT
    b.id                                          AS branch_id,
    b.code                                        AS hub_code,
    b.name                                        AS hub_name,
    b.area                                        AS hub_area,
    s.id                                          AS service_id,
    s.code                                        AS service_code,
    s.name                                        AS service_name,
    s.vehicle_type,
    s.category,
    s.base_price                                  AS global_base_rate,
    hso.custom_price                              AS hub_custom_rate,
    COALESCE(hso.custom_price, s.base_price)      AS effective_rate,
    COALESCE(hso.available, TRUE)                 AS available_at_hub
FROM branches b
CROSS JOIN repair_services s
LEFT JOIN hub_service_offerings hso
       ON hso.branch_id = b.id AND hso.service_id = s.id
WHERE b.active = TRUE AND s.active = TRUE;

CREATE OR REPLACE VIEW v_hub_booking_summary AS
SELECT
    b.id                                                            AS branch_id,
    b.code                                                          AS hub_code,
    b.name                                                          AS hub_name,
    b.area,
    COUNT(bk.id)                                                    AS total_bookings,
    SUM(CASE WHEN bk.status = 'PENDING' THEN 1 ELSE 0 END)          AS pending_bookings,
    SUM(CASE WHEN bk.status = 'COMPLETED' THEN 1 ELSE 0 END)        AS completed_bookings,
    COALESCE(SUM(CASE WHEN bk.status = 'COMPLETED' THEN bk.total_amount ELSE 0 END), 0) AS completed_revenue,
    COALESCE(SUM(CASE WHEN bk.status <> 'CANCELLED' THEN bk.total_amount ELSE 0 END), 0) AS projected_revenue
FROM branches b
LEFT JOIN bookings bk ON bk.branch_id = b.id
GROUP BY b.id, b.code, b.name, b.area;
