ALTER TABLE ucp_category ADD COLUMN IF NOT EXISTS is_active BOOLEAN NOT NULL DEFAULT TRUE;

CREATE TABLE IF NOT EXISTS ucp_category (
  id VARCHAR(36) PRIMARY KEY, created_at TIMESTAMP NOT NULL, updated_at TIMESTAMP,
  name VARCHAR(120) NOT NULL, parent_id VARCHAR(36),
  is_active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS ucp_dispute (
  id VARCHAR(36) PRIMARY KEY, created_at TIMESTAMP NOT NULL, updated_at TIMESTAMP,
  customer_id VARCHAR(36) NOT NULL,
  order_id VARCHAR(36),
  subject VARCHAR(180) NOT NULL,
  description TEXT,
  status VARCHAR(32) NOT NULL DEFAULT 'OPEN',
  resolution TEXT,
  resolved_by VARCHAR(36),
  resolved_at TIMESTAMP
);
