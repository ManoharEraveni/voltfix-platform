-- =============================================================================
-- VoltFix Hyderabad — Initial Seed Data (Hubs, Services & Custom Hub Rate)
-- File: database/02_seed_initial_data.sql
--
-- Note on Login Accounts (users table):
--   When you start admin-portal with the mysql profile for the first time,
--   DataSeeder.java automatically inserts BCrypt-hashed accounts for:
--     - Super Admin: admin@voltfixhyd.in (password supplied by ADMIN_SEED_PASSWORD)
--     - All 6 Hub Logins: madhapur@, kukatpally@, banjarahills@,
--       secunderabad@, dilsukhnagar@, uppal@voltfixhyd.in (HUB_SEED_PASSWORD)
--     - 4 Mechanics: ramesh@, suresh@, arjun@, praveen@voltfixhyd.in (MECHANIC_SEED_PASSWORD)
--   That guarantees real BCrypt password hashes with zero manual hashing needed.
-- =============================================================================

USE voltfix_hyd;

-- 1. Seed 6 Hyderabad Hubs
INSERT IGNORE INTO branches
    (code, name, area, address, pincode, phone, whatsapp_number, latitude, longitude, open_hours, active)
VALUES
    ('HYD-MAD', 'VoltFix Madhapur Hub', 'Madhapur',
     'Plot 42, 100 Feet Road, Near Cyber Towers, Madhapur, Hyderabad', '500081',
     '+91 90001 11001', '919000111001', 17.4483, 78.3915, '8:00 AM - 9:00 PM', TRUE),
    ('HYD-KPH', 'VoltFix Kukatpally Hub', 'Kukatpally (KPHB)',
     'Road No. 1, Phase 3, Near Forum Sujana Mall, KPHB, Hyderabad', '500072',
     '+91 90001 11002', '919000111002', 17.4948, 78.3996, '8:00 AM - 9:00 PM', TRUE),
    ('HYD-BNJ', 'VoltFix Banjara Hills Hub', 'Banjara Hills',
     'Road No. 12, Opposite KBR Park Gate, Banjara Hills, Hyderabad', '500034',
     '+91 90001 11003', '919000111003', 17.4126, 78.4482, '8:30 AM - 8:30 PM', TRUE),
    ('HYD-SEC', 'VoltFix Secunderabad Hub', 'Secunderabad',
     'Sardar Patel Road, Near Paradise Metro Station, Secunderabad', '500003',
     '+91 90001 11004', '919000111004', 17.4399, 78.4983, '8:00 AM - 8:30 PM', TRUE),
    ('HYD-DSK', 'VoltFix Dilsukhnagar Hub', 'Dilsukhnagar',
     'Main Road, Near Chaitanyapuri Metro Pillar 1528, Hyderabad', '500060',
     '+91 90001 11005', '919000111005', 17.3688, 78.5247, '8:00 AM - 9:00 PM', TRUE),
    ('HYD-UPL', 'VoltFix Uppal Hub', 'Uppal',
     'NH-163, Near Uppal Metro Station, Hyderabad', '500039',
     '+91 90001 11006', '919000111006', 17.4018, 78.5602, '8:30 AM - 8:30 PM', TRUE);

-- 2. Seed 14 Global EV Repair Services
INSERT IGNORE INTO repair_services
    (code, name, description, category, vehicle_type, base_price, estimated_minutes, warranty_days, doorstep_eligible, active)
VALUES
    ('SCT-DIAG', 'Full EV Diagnostics & Fault Scan',
     'Complete battery health check, error code reading, wiring inspection, and controller test report.',
     'GENERAL_SERVICE', 'EV_SCOOTER', 299.00, 30, 15, TRUE, TRUE),
    ('SCT-BAT', 'Battery Health & BMS Calibration',
     'Cell voltage balancing, BMS reset, thermal sensor check, and SOC calibration for lithium-ion packs.',
     'BATTERY', 'EV_SCOOTER', 799.00, 60, 60, TRUE, TRUE),
    ('SCT-CHG', 'Charger & Charging Port Repair',
     'Fix slow charging, loose socket pins, flap lock issues, or DC-DC charger adapter fault.',
     'CHARGING', 'EV_SCOOTER', 499.00, 45, 45, TRUE, TRUE),
    ('SCT-MOT', 'Hub Motor & Hall Sensor Service',
     'Diagnosis and repair of motor jerking, hall sensor replacement, and waterproofing seal check.',
     'MOTOR_CONTROLLER', 'EV_SCOOTER', 1199.00, 90, 90, FALSE, TRUE),
    ('SCT-GEN', 'Periodic EV Scooter Tune-Up',
     'Belt tension check, brake pad inspection, software diagnostics, steering grease, and full safety check.',
     'GENERAL_SERVICE', 'EV_SCOOTER', 549.00, 50, 30, TRUE, TRUE),
    ('SCT-BRK', 'Disc Brake Pads & Tyre Puncture Fix',
     'Tubeless puncture seal, brake caliper cleaning, lever adjustment, and brake fluid top-up.',
     'BRAKES_TYRES', 'EV_SCOOTER', 349.00, 35, 30, TRUE, TRUE),
    ('SCT-EMG', 'Dead EV Jump-Start & Roadside Assist',
     'Emergency doorstep booster charge to reach nearest charging station or branch workshop.',
     'EMERGENCY', 'EV_SCOOTER', 449.00, 40, 7, TRUE, TRUE),
    ('BIK-DIAG', 'EV Motorcycle Diagnostic Scan',
     'Mid-drive motor telemetry, battery pack resistance test, and controller fault inspection.',
     'GENERAL_SERVICE', 'EV_BIKE', 399.00, 40, 15, TRUE, TRUE),
    ('BIK-CTRL', 'Controller & Throttle Calibration',
     'Throttle sensor testing, regen braking tuning, and MOSFET health evaluation.',
     'MOTOR_CONTROLLER', 'EV_BIKE', 999.00, 75, 60, TRUE, TRUE),
    ('BIK-BAT', 'Battery Pack BMS Repair',
     'Deep diagnostic and BMS protection circuit repair for EV motorcycles.',
     'BATTERY', 'EV_BIKE', 1299.00, 100, 90, FALSE, TRUE),
    ('AUT-BAT', 'EV Auto Battery Bank Balancing',
     'Full pack voltage check, terminal cleaning, lug replacement, and BMS tuning for 3-wheeler EVs.',
     'BATTERY', 'EV_AUTO', 899.00, 75, 45, TRUE, TRUE),
    ('AUT-CTRL', '3-Wheeler Controller & Wiring Fix',
     'Fix pickup drop, reverse gear fault, wiring harness shorts, and contactor check.',
     'MOTOR_CONTROLLER', 'EV_AUTO', 1149.00, 90, 60, TRUE, TRUE),
    ('CAR-DIAG', 'EV Car 12V & HV Health Checkup',
     '12V auxiliary battery load test, OBD-II EV error scan, coolant level, and charging port check.',
     'GENERAL_SERVICE', 'EV_CAR', 999.00, 60, 30, TRUE, TRUE),
    ('CAR-EMG', 'EV Car Dead 12V Battery Jump-Start',
     'Emergency doorstep jump-start for locked/unresponsive EV cars caused by discharged 12V battery.',
     'EMERGENCY', 'EV_CAR', 749.00, 40, 15, TRUE, TRUE);

-- 3. Sample Per-Hub Custom Rate Override (Madhapur offers Diagnostics at ₹249)
INSERT INTO hub_service_offerings (branch_id, service_id, custom_price, available)
SELECT b.id, s.id, 249.00, TRUE
FROM branches b
JOIN repair_services s ON s.code = 'SCT-DIAG'
WHERE b.code = 'HYD-MAD'
ON DUPLICATE KEY UPDATE custom_price = 249.00, available = TRUE;
