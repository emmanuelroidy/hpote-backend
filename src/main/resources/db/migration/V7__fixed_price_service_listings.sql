ALTER TABLE ucp_service_listing
    ADD COLUMN IF NOT EXISTS pricing_model VARCHAR(32) NOT NULL DEFAULT 'QUOTE',
    ADD COLUMN IF NOT EXISTS price NUMERIC(19,2),
    ADD COLUMN IF NOT EXISTS currency VARCHAR(3),
    ADD COLUMN IF NOT EXISTS service_mode VARCHAR(32) NOT NULL DEFAULT 'ONSITE',
    ADD COLUMN IF NOT EXISTS coverage TEXT;

ALTER TABLE ucp_service_booking
    ADD COLUMN IF NOT EXISTS listing_id VARCHAR(36);

CREATE INDEX IF NOT EXISTS idx_ucp_service_listing_discovery
    ON ucp_service_listing(status, profession_id, pricing_model);
