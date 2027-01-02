-- =============================================================================
-- VoltFix Hyderabad — Useful Admin & Reporting SQL Queries
-- File: database/03_useful_admin_queries.sql
-- =============================================================================

USE voltfix_hyd;

-- 1. List every Hyderabad Hub alongside its dedicated HUB_MANAGER login email
SELECT
    b.code        AS hub_code,
    b.name        AS hub_name,
    b.area,
    b.phone       AS hub_phone,
    b.active      AS hub_active,
    u.full_name   AS manager_name,
    u.email       AS login_email,
    u.role
FROM branches b
LEFT JOIN users u
       ON u.branch_id = b.id AND u.role = 'HUB_MANAGER'
ORDER BY b.name;

-- 2. View ALL effective repair rates for a specific hub (e.g., Madhapur)
SELECT
    hub_name,
    service_code,
    service_name,
    vehicle_type,
    global_base_rate,
    hub_custom_rate,
    effective_rate,
    available_at_hub
FROM v_hub_effective_rates
WHERE hub_code = 'HYD-MAD'
ORDER BY vehicle_type, service_name;

-- 3. Set a custom rate at a specific hub (example: Kukatpally sets Tune-Up to ₹499)
INSERT INTO hub_service_offerings (branch_id, service_id, custom_price, available)
SELECT b.id, s.id, 499.00, TRUE
FROM branches b, repair_services s
WHERE b.code = 'HYD-KPH' AND s.code = 'SCT-GEN'
ON DUPLICATE KEY UPDATE custom_price = 499.00, available = TRUE;

-- 4. Disable a service at a specific hub (example: Uppal temporarily disables Motor Service)
INSERT INTO hub_service_offerings (branch_id, service_id, custom_price, available)
SELECT b.id, s.id, NULL, FALSE
FROM branches b, repair_services s
WHERE b.code = 'HYD-UPL' AND s.code = 'SCT-MOT'
ON DUPLICATE KEY UPDATE available = FALSE;

-- 5. Update a global default repair rate across all hubs without custom overrides
UPDATE repair_services
SET base_price = 349.00
WHERE code = 'SCT-DIAG';

-- 6. Hub-wise booking count & revenue report
SELECT * FROM v_hub_booking_summary
ORDER BY projected_revenue DESC;

-- 7. Full booking details with hub, assigned mechanic, and booked services
SELECT
    bk.booking_code,
    bk.customer_name,
    bk.customer_phone,
    bk.vehicle_brand_model,
    b.name                                         AS assigned_hub,
    COALESCE(m.full_name, 'Unassigned')            AS mechanic,
    bk.service_mode,
    bk.distance_km,
    bk.total_amount,
    bk.status,
    bk.payment_status,
    GROUP_CONCAT(bi.service_name SEPARATOR ', ')   AS booked_services
FROM bookings bk
JOIN branches b ON b.id = bk.branch_id
LEFT JOIN users m ON m.id = bk.assigned_mechanic_id
LEFT JOIN booking_items bi ON bi.booking_id = bk.id
GROUP BY bk.id
ORDER BY bk.created_at DESC;

-- 8. List all mechanics per hub
SELECT
    b.name AS hub_name,
    u.full_name AS mechanic_name,
    u.email,
    u.phone,
    u.specialization,
    u.available,
    u.active
FROM users u
LEFT JOIN branches b ON b.id = u.branch_id
WHERE u.role = 'MECHANIC'
ORDER BY b.name, u.full_name;
