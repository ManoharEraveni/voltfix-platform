-- Apply once to an existing MySQL database before starting either portal.
-- The startup migration then seeds each pre-existing hub's former default catalog.
ALTER TABLE branches
    ADD COLUMN service_catalog_initialized BOOLEAN NOT NULL DEFAULT FALSE;
