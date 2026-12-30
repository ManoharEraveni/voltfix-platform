-- Apply once to an existing MySQL database before deploying mechanic live location.
ALTER TABLE users
    ADD COLUMN mechanic_location_latitude DOUBLE NULL,
    ADD COLUMN mechanic_location_longitude DOUBLE NULL,
    ADD COLUMN mechanic_location_updated_at DATETIME(6) NULL;
