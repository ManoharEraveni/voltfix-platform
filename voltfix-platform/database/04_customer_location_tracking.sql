-- Apply once to an existing MySQL Workbench database before starting either portal.
ALTER TABLE bookings
    ADD COLUMN customer_tracking_latitude DOUBLE NULL,
    ADD COLUMN customer_tracking_longitude DOUBLE NULL,
    ADD COLUMN customer_tracking_updated_at DATETIME(6) NULL;
