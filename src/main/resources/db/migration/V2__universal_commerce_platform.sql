CREATE TABLE IF NOT EXISTS ucp_business (
  id VARCHAR(36) PRIMARY KEY, created_at TIMESTAMP NOT NULL, updated_at TIMESTAMP,
  owner_id VARCHAR(36) NOT NULL, name VARCHAR(180) NOT NULL, description TEXT,
  status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE', latitude DOUBLE PRECISION, longitude DOUBLE PRECISION
);
CREATE TABLE IF NOT EXISTS ucp_branch (
  id VARCHAR(36) PRIMARY KEY, created_at TIMESTAMP NOT NULL, updated_at TIMESTAMP,
  business_id VARCHAR(36) NOT NULL, name VARCHAR(180) NOT NULL, address TEXT,
  latitude DOUBLE PRECISION, longitude DOUBLE PRECISION, status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE'
);
CREATE TABLE IF NOT EXISTS ucp_business_member (
  id VARCHAR(36) PRIMARY KEY, created_at TIMESTAMP NOT NULL, updated_at TIMESTAMP,
  business_id VARCHAR(36) NOT NULL, user_id VARCHAR(36) NOT NULL,
  role VARCHAR(32) NOT NULL, status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE',
  UNIQUE (business_id, user_id)
);
CREATE TABLE IF NOT EXISTS ucp_category (
  id VARCHAR(36) PRIMARY KEY, created_at TIMESTAMP NOT NULL, updated_at TIMESTAMP,
  name VARCHAR(120) NOT NULL, parent_id VARCHAR(36)
);
CREATE TABLE IF NOT EXISTS ucp_product (
  id VARCHAR(36) PRIMARY KEY, created_at TIMESTAMP NOT NULL, updated_at TIMESTAMP,
  business_id VARCHAR(36) NOT NULL, category_id VARCHAR(36), name VARCHAR(180) NOT NULL,
  description TEXT, status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE'
);
CREATE TABLE IF NOT EXISTS ucp_variant (
  id VARCHAR(36) PRIMARY KEY, created_at TIMESTAMP NOT NULL, updated_at TIMESTAMP,
  product_id VARCHAR(36) NOT NULL, sku VARCHAR(100), name VARCHAR(120),
  price NUMERIC(19,2) NOT NULL, currency VARCHAR(3) NOT NULL DEFAULT 'TZS', status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE'
);
CREATE TABLE IF NOT EXISTS ucp_inventory (
  id VARCHAR(36) PRIMARY KEY, created_at TIMESTAMP NOT NULL, updated_at TIMESTAMP,
  branch_id VARCHAR(36) NOT NULL, variant_id VARCHAR(36) NOT NULL,
  quantity NUMERIC(19,3) NOT NULL DEFAULT 0,
  UNIQUE (branch_id, variant_id)
);

CREATE TABLE IF NOT EXISTS ucp_inventory_ledger (
  id VARCHAR(36) PRIMARY KEY, created_at TIMESTAMP NOT NULL, updated_at TIMESTAMP,
  inventory_id VARCHAR(36) NOT NULL, actor_id VARCHAR(36) NOT NULL,
  delta NUMERIC(19,3) NOT NULL, reason VARCHAR(255), balance_after NUMERIC(19,3) NOT NULL
);
CREATE TABLE IF NOT EXISTS ucp_address (
  id VARCHAR(36) PRIMARY KEY, created_at TIMESTAMP NOT NULL, updated_at TIMESTAMP,
  user_id VARCHAR(36) NOT NULL, label VARCHAR(80), address TEXT,
  latitude DOUBLE PRECISION, longitude DOUBLE PRECISION
);
CREATE TABLE IF NOT EXISTS ucp_cart (
  id VARCHAR(36) PRIMARY KEY, created_at TIMESTAMP NOT NULL, updated_at TIMESTAMP,
  user_id VARCHAR(36) NOT NULL, currency VARCHAR(3) NOT NULL DEFAULT 'TZS',
  status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE'
);
CREATE TABLE IF NOT EXISTS ucp_cart_item (
  id VARCHAR(36) PRIMARY KEY, created_at TIMESTAMP NOT NULL, updated_at TIMESTAMP,
  cart_id VARCHAR(36) NOT NULL, branch_id VARCHAR(36) NOT NULL,
  variant_id VARCHAR(36) NOT NULL, quantity NUMERIC(19,3) NOT NULL
);
CREATE TABLE IF NOT EXISTS ucp_parent_order (
  id VARCHAR(36) PRIMARY KEY, created_at TIMESTAMP NOT NULL, updated_at TIMESTAMP,
  customer_id VARCHAR(36) NOT NULL, currency VARCHAR(3) NOT NULL,
  total NUMERIC(19,2) NOT NULL, status VARCHAR(32) NOT NULL,
  delivery_address_id VARCHAR(36), idempotency_key VARCHAR(128),
  UNIQUE (customer_id, idempotency_key)
);
CREATE TABLE IF NOT EXISTS ucp_seller_order (
  id VARCHAR(36) PRIMARY KEY, created_at TIMESTAMP NOT NULL, updated_at TIMESTAMP,
  parent_order_id VARCHAR(36) NOT NULL, business_id VARCHAR(36) NOT NULL,
  branch_id VARCHAR(36) NOT NULL, status VARCHAR(32) NOT NULL,
  subtotal NUMERIC(19,2) NOT NULL, currency VARCHAR(3) NOT NULL
);
CREATE TABLE IF NOT EXISTS ucp_order_item (
  id VARCHAR(36) PRIMARY KEY, created_at TIMESTAMP NOT NULL, updated_at TIMESTAMP,
  seller_order_id VARCHAR(36) NOT NULL, variant_id VARCHAR(36) NOT NULL,
  quantity NUMERIC(19,3) NOT NULL, unit_price NUMERIC(19,2) NOT NULL
);

CREATE TABLE IF NOT EXISTS ucp_transport_provider (
  id VARCHAR(36) PRIMARY KEY, created_at TIMESTAMP NOT NULL, updated_at TIMESTAMP,
  user_id VARCHAR(36) NOT NULL, name VARCHAR(180), status VARCHAR(32) NOT NULL DEFAULT 'PENDING'
);
CREATE TABLE IF NOT EXISTS ucp_transport_request (
  id VARCHAR(36) PRIMARY KEY, created_at TIMESTAMP NOT NULL, updated_at TIMESTAMP,
  customer_id VARCHAR(36) NOT NULL, cargo TEXT, pickup_address TEXT,
  pickup_lat DOUBLE PRECISION, pickup_lng DOUBLE PRECISION,
  dropoff_address TEXT, dropoff_lat DOUBLE PRECISION, dropoff_lng DOUBLE PRECISION,
  status VARCHAR(32) NOT NULL DEFAULT 'OPEN'
);
CREATE TABLE IF NOT EXISTS ucp_transport_quote (
  id VARCHAR(36) PRIMARY KEY, created_at TIMESTAMP NOT NULL, updated_at TIMESTAMP,
  request_id VARCHAR(36) NOT NULL, provider_id VARCHAR(36) NOT NULL,
  amount NUMERIC(19,2) NOT NULL, currency VARCHAR(3) NOT NULL,
  status VARCHAR(32) NOT NULL DEFAULT 'PENDING'
);
CREATE TABLE IF NOT EXISTS ucp_transport_booking (
  id VARCHAR(36) PRIMARY KEY, created_at TIMESTAMP NOT NULL, updated_at TIMESTAMP,
  request_id VARCHAR(36) NOT NULL, quote_id VARCHAR(36) NOT NULL,
  provider_id VARCHAR(36) NOT NULL, customer_id VARCHAR(36) NOT NULL,
  status VARCHAR(32) NOT NULL DEFAULT 'BOOKED'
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

CREATE TABLE IF NOT EXISTS ucp_payment (
  id VARCHAR(36) PRIMARY KEY, created_at TIMESTAMP NOT NULL, updated_at TIMESTAMP,
  order_id VARCHAR(36), customer_id VARCHAR(36) NOT NULL,
  provider VARCHAR(80) NOT NULL, external_reference VARCHAR(180),
  amount NUMERIC(19,2) NOT NULL, currency VARCHAR(3) NOT NULL,
  status VARCHAR(32) NOT NULL DEFAULT 'INITIATED',
  idempotency_key VARCHAR(128), UNIQUE (customer_id, idempotency_key)
);
CREATE TABLE IF NOT EXISTS ucp_payment_webhook (
  id VARCHAR(36) PRIMARY KEY, created_at TIMESTAMP NOT NULL, updated_at TIMESTAMP,
  provider VARCHAR(80) NOT NULL, idempotency_key VARCHAR(180) NOT NULL,
  payload TEXT, status VARCHAR(32) NOT NULL DEFAULT 'RECEIVED',
  payment_id VARCHAR(36),
  UNIQUE (provider, idempotency_key)
);
CREATE TABLE IF NOT EXISTS ucp_idempotency (
  id VARCHAR(36) PRIMARY KEY, created_at TIMESTAMP NOT NULL, updated_at TIMESTAMP,
  actor_id VARCHAR(36) NOT NULL, scope VARCHAR(180) NOT NULL,
  idempotency_key VARCHAR(128) NOT NULL, response_body TEXT,
  UNIQUE (actor_id, scope, idempotency_key)
);
