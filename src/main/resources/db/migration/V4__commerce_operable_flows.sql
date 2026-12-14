CREATE TABLE IF NOT EXISTS ucp_address (
  id VARCHAR(36) PRIMARY KEY, created_at TIMESTAMP NOT NULL, updated_at TIMESTAMP,
  user_id VARCHAR(36) NOT NULL, label VARCHAR(80), address TEXT,
  latitude DOUBLE PRECISION, longitude DOUBLE PRECISION
);

CREATE TABLE IF NOT EXISTS ucp_vehicle (
  id VARCHAR(36) PRIMARY KEY, created_at TIMESTAMP NOT NULL, updated_at TIMESTAMP,
  provider_id VARCHAR(36) NOT NULL, registration_number VARCHAR(80) NOT NULL,
  vehicle_type VARCHAR(80), capacity VARCHAR(80), status VARCHAR(32) NOT NULL DEFAULT 'PENDING'
);

CREATE TABLE IF NOT EXISTS ucp_transport_tracking (
  id VARCHAR(36) PRIMARY KEY, created_at TIMESTAMP NOT NULL, updated_at TIMESTAMP,
  booking_id VARCHAR(36) NOT NULL, latitude DOUBLE PRECISION NOT NULL,
  longitude DOUBLE PRECISION NOT NULL, note TEXT
);

CREATE TABLE IF NOT EXISTS ucp_transport_proof (
  id VARCHAR(36) PRIMARY KEY, created_at TIMESTAMP NOT NULL, updated_at TIMESTAMP,
  booking_id VARCHAR(36) NOT NULL, media_url TEXT NOT NULL,
  proof_type VARCHAR(32) NOT NULL DEFAULT 'DELIVERY', note TEXT
);

CREATE TABLE IF NOT EXISTS ucp_fulfilment (
  id VARCHAR(36) PRIMARY KEY, created_at TIMESTAMP NOT NULL, updated_at TIMESTAMP,
  seller_order_id VARCHAR(36) NOT NULL, method VARCHAR(32) NOT NULL,
  status VARCHAR(32) NOT NULL DEFAULT 'REQUESTED',
  transport_booking_id VARCHAR(36)
);

CREATE TABLE IF NOT EXISTS ucp_refund (
  id VARCHAR(36) PRIMARY KEY, created_at TIMESTAMP NOT NULL, updated_at TIMESTAMP,
  payment_id VARCHAR(36) NOT NULL, requester_id VARCHAR(36) NOT NULL,
  amount NUMERIC(19,2) NOT NULL, currency VARCHAR(3) NOT NULL,
  reason TEXT, status VARCHAR(32) NOT NULL DEFAULT 'REQUESTED',
  idempotency_key VARCHAR(128),
  UNIQUE (requester_id, idempotency_key)
);

CREATE TABLE IF NOT EXISTS ucp_audit (
  id VARCHAR(36) PRIMARY KEY, created_at TIMESTAMP NOT NULL, updated_at TIMESTAMP,
  actor_id VARCHAR(36) NOT NULL, action VARCHAR(120) NOT NULL,
  resource_type VARCHAR(80) NOT NULL, resource_id VARCHAR(36),
  details TEXT
);

CREATE TABLE IF NOT EXISTS ucp_service_listing (
  id VARCHAR(36) PRIMARY KEY, created_at TIMESTAMP NOT NULL, updated_at TIMESTAMP,
  provider_user_id VARCHAR(36) NOT NULL, profession_id VARCHAR(36),
  title VARCHAR(180) NOT NULL, description TEXT, status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE'
);

CREATE TABLE IF NOT EXISTS ucp_service_quote (
  id VARCHAR(36) PRIMARY KEY, created_at TIMESTAMP NOT NULL, updated_at TIMESTAMP,
  request_id VARCHAR(36) NOT NULL, provider_user_id VARCHAR(36) NOT NULL,
  amount NUMERIC(19,2) NOT NULL, currency VARCHAR(3) NOT NULL,
  status VARCHAR(32) NOT NULL DEFAULT 'PENDING'
);

CREATE TABLE IF NOT EXISTS ucp_service_booking (
  id VARCHAR(36) PRIMARY KEY, created_at TIMESTAMP NOT NULL, updated_at TIMESTAMP,
  request_id VARCHAR(36) NOT NULL, customer_id VARCHAR(36) NOT NULL,
  provider_user_id VARCHAR(36) NOT NULL, quote_id VARCHAR(36),
  amount NUMERIC(19,2) NOT NULL, currency VARCHAR(3) NOT NULL,
  status VARCHAR(32) NOT NULL DEFAULT 'BOOKED'
);
