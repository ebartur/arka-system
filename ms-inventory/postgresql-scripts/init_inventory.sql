-- Inventory DB initialization script

CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE IF NOT EXISTS products (
    id          VARCHAR(36)    PRIMARY KEY DEFAULT gen_random_uuid()::text,
    sku         VARCHAR(50)    NOT NULL UNIQUE,
    name        VARCHAR(200)   NOT NULL,
    price       NUMERIC(15,2)  NOT NULL CHECK (price >= 0),
    stock       INTEGER        NOT NULL DEFAULT 0 CHECK (stock >= 0),
    minimum_threshold INTEGER  NOT NULL DEFAULT 10,
    alert_sent  BOOLEAN        NOT NULL DEFAULT FALSE,
    category    VARCHAR(100),
    created_at  TIMESTAMPTZ    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMPTZ    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

ALTER TABLE products
    ADD COLUMN IF NOT EXISTS minimum_threshold INTEGER NOT NULL DEFAULT 10;

ALTER TABLE products
    ADD COLUMN IF NOT EXISTS alert_sent BOOLEAN NOT NULL DEFAULT FALSE;

CREATE INDEX IF NOT EXISTS idx_products_category ON products (category);

CREATE TABLE IF NOT EXISTS stock_history (
    id              VARCHAR(36)   PRIMARY KEY DEFAULT gen_random_uuid()::text,
    product_id      VARCHAR(36)   NOT NULL REFERENCES products(id),
    delta           INTEGER       NOT NULL,
    previous_stock  INTEGER       NOT NULL,
    new_stock       INTEGER       NOT NULL CHECK (new_stock >= 0),
    reason          VARCHAR(120)  NOT NULL,
    reference       VARCHAR(120),
    occurred_at     TIMESTAMPTZ   NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_stock_history_product_id ON stock_history (product_id);
CREATE INDEX IF NOT EXISTS idx_stock_history_occurred_at ON stock_history (occurred_at DESC);

CREATE TABLE IF NOT EXISTS outbox_events (
    id              VARCHAR(36)   PRIMARY KEY DEFAULT gen_random_uuid()::text,
    aggregate_type  VARCHAR(40)   NOT NULL,
    aggregate_id    VARCHAR(36)   NOT NULL,
    event_type      VARCHAR(100)  NOT NULL,
    payload         JSONB         NOT NULL,
    status          VARCHAR(20)   NOT NULL,
    occurred_at     TIMESTAMPTZ   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status_updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    attempt_count   INTEGER       NOT NULL DEFAULT 0,
    last_error      VARCHAR(500)
);

ALTER TABLE outbox_events
    ADD COLUMN IF NOT EXISTS status_updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP;

ALTER TABLE outbox_events
    ADD COLUMN IF NOT EXISTS attempt_count INTEGER NOT NULL DEFAULT 0;

ALTER TABLE outbox_events
    ADD COLUMN IF NOT EXISTS last_error VARCHAR(500);

CREATE INDEX IF NOT EXISTS idx_outbox_status_occurred_at ON outbox_events (status, occurred_at);
CREATE INDEX IF NOT EXISTS idx_outbox_status_updated_at ON outbox_events (status, status_updated_at);

CREATE TABLE IF NOT EXISTS processed_order_events (
    order_id        VARCHAR(36)   PRIMARY KEY,
    status          VARCHAR(20)   NOT NULL,
    reason          VARCHAR(120),
    occurred_at     TIMESTAMPTZ   NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_processed_order_events_status ON processed_order_events (status);

-- Seed data without relying on file encoding
INSERT INTO products (sku, name, price, stock, category) VALUES
    ('KB-MECH-001',  U&'Teclado Mec\00E1nico RGB',  189000.00,   50, U&'Perif\00E9ricos'),
    ('MS-WIRE-002',  U&'Mouse Inal\00E1mbrico Pro',   95000.00, 120, U&'Perif\00E9ricos'),
    ('MN-UW-003',    'Monitor Ultrawide 34"',       1450000.00,  15, 'Monitores'),
    ('GPU-RTX-004',  'GPU RTX 4070 Ti',             3200000.00,   8, 'Hardware'),
    ('RAM-DDR5-005', 'Memoria RAM DDR5 32GB',        420000.00,  60, 'Hardware')
ON CONFLICT (sku) DO NOTHING;
