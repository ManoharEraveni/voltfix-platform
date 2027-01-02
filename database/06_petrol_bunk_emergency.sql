-- Apply once to an existing MySQL database before starting the updated portals.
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

ALTER TABLE users ADD COLUMN petrol_bunk_id BIGINT NULL;
ALTER TABLE users
    ADD CONSTRAINT fk_users_petrol_bunk FOREIGN KEY (petrol_bunk_id) REFERENCES petrol_bunks(id)
    ON UPDATE CASCADE ON DELETE SET NULL;
ALTER TABLE users DROP CHECK chk_users_role;
ALTER TABLE users ADD CONSTRAINT chk_users_role
    CHECK (role IN ('ADMIN', 'HUB_MANAGER', 'MECHANIC', 'PETROL_BUNK_MEMBER'));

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
