CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE IF NOT EXISTS orders (
    id              VARCHAR(36)   PRIMARY KEY DEFAULT gen_random_uuid()::text,
    customer_id     VARCHAR(100)  NOT NULL,
    customer_email  VARCHAR(150),
    reference       VARCHAR(100),
    sku             VARCHAR(50)   NOT NULL,
    quantity        INTEGER       NOT NULL DEFAULT 0 CHECK (quantity >= 0),
    total_amount    NUMERIC(15,2) NOT NULL CHECK (total_amount >= 0),
    status          VARCHAR(30)   NOT NULL DEFAULT 'PENDING',
    created_at      TIMESTAMP     NOT NULL DEFAULT now(),
    updated_at      TIMESTAMP     NOT NULL DEFAULT now()
);

ALTER TABLE orders ADD COLUMN IF NOT EXISTS customer_email VARCHAR(150);
ALTER TABLE orders ADD COLUMN IF NOT EXISTS reference VARCHAR(100);
ALTER TABLE orders ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP NOT NULL DEFAULT now();
ALTER TABLE orders ADD COLUMN IF NOT EXISTS sku VARCHAR(50);
ALTER TABLE orders ADD COLUMN IF NOT EXISTS quantity INTEGER NOT NULL DEFAULT 0;

CREATE UNIQUE INDEX IF NOT EXISTS uk_orders_reference ON orders (reference);
CREATE INDEX IF NOT EXISTS idx_orders_customer_id ON orders (customer_id);
CREATE INDEX IF NOT EXISTS idx_orders_status ON orders (status);
CREATE INDEX IF NOT EXISTS idx_orders_created_at ON orders (created_at DESC);

CREATE TABLE IF NOT EXISTS order_items (
    id            VARCHAR(36)   PRIMARY KEY DEFAULT gen_random_uuid()::text,
    order_id      VARCHAR(36)   NOT NULL,
    product_id    VARCHAR(36)   NOT NULL,
    sku           VARCHAR(50)   NOT NULL,
    product_name  VARCHAR(200),
    quantity      INTEGER       NOT NULL CHECK (quantity > 0),
    unit_price    NUMERIC(15,2) NOT NULL CHECK (unit_price >= 0),
    line_total    NUMERIC(15,2) NOT NULL CHECK (line_total >= 0),
    created_at    TIMESTAMP     NOT NULL DEFAULT now(),
    CONSTRAINT fk_order_items_order
        FOREIGN KEY (order_id) REFERENCES orders(id)
        ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_order_items_order_id ON order_items (order_id);
CREATE INDEX IF NOT EXISTS idx_order_items_product_id ON order_items (product_id);

CREATE TABLE IF NOT EXISTS outbox_events (
    id              VARCHAR(36) PRIMARY KEY DEFAULT gen_random_uuid()::text,
    aggregate_type  VARCHAR(50) NOT NULL,
    aggregate_id    VARCHAR(36) NOT NULL,
    event_type      VARCHAR(120) NOT NULL,
    payload         JSONB NOT NULL,
    status            VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    occurred_at       TIMESTAMP NOT NULL DEFAULT now(),
    status_updated_at TIMESTAMP NOT NULL DEFAULT now(),
    attempt_count     INTEGER NOT NULL DEFAULT 0,
    last_error        VARCHAR(500)
);

ALTER TABLE outbox_events ADD COLUMN IF NOT EXISTS status_updated_at TIMESTAMP NOT NULL DEFAULT now();
ALTER TABLE outbox_events ADD COLUMN IF NOT EXISTS attempt_count INTEGER NOT NULL DEFAULT 0;
ALTER TABLE outbox_events ADD COLUMN IF NOT EXISTS last_error VARCHAR(500);

CREATE INDEX IF NOT EXISTS idx_outbox_events_status ON outbox_events (status);
CREATE INDEX IF NOT EXISTS idx_outbox_events_aggregate_id ON outbox_events (aggregate_id);
CREATE INDEX IF NOT EXISTS idx_outbox_events_occurred_at ON outbox_events (occurred_at);
CREATE INDEX IF NOT EXISTS idx_outbox_events_status_updated_at ON outbox_events (status, status_updated_at);