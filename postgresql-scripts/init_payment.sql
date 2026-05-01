-- ===================================================
-- Arka · db_payment · Initialization Script
-- Microservice: ms-payment (Simulador de Pagos)
-- ===================================================
CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE IF NOT EXISTS payments (
    id                    VARCHAR(36)    PRIMARY KEY DEFAULT gen_random_uuid()::text,
    reference             VARCHAR(100),
    customer_email        VARCHAR(150),
    amount                NUMERIC(15,2)  NOT NULL CHECK (amount >= 0),
    status                VARCHAR(30)    NOT NULL DEFAULT 'APPROVED',
    payment_method        VARCHAR(50),
    payment_token_masked  VARCHAR(80),
    provider_response     VARCHAR(120),
    reason                VARCHAR(120),
    processed_at          TIMESTAMP      NOT NULL DEFAULT now(),
    refunded_at           TIMESTAMP
);

ALTER TABLE payments ADD COLUMN IF NOT EXISTS reference VARCHAR(100);
ALTER TABLE payments ADD COLUMN IF NOT EXISTS customer_email VARCHAR(150);
ALTER TABLE payments ADD COLUMN IF NOT EXISTS payment_token_masked VARCHAR(80);
ALTER TABLE payments ADD COLUMN IF NOT EXISTS provider_response VARCHAR(120);
ALTER TABLE payments ADD COLUMN IF NOT EXISTS reason VARCHAR(120);
ALTER TABLE payments ADD COLUMN IF NOT EXISTS refunded_at TIMESTAMP;

DO $$
BEGIN
    IF EXISTS (
        SELECT 1
        FROM information_schema.columns
        WHERE table_schema = 'public'
          AND table_name = 'payments'
          AND column_name = 'order_id'
          AND is_nullable = 'NO'
    ) THEN
        EXECUTE 'ALTER TABLE payments ALTER COLUMN order_id DROP NOT NULL';
    END IF;
END $$;

CREATE UNIQUE INDEX IF NOT EXISTS uk_payments_reference ON payments (reference);
CREATE INDEX IF NOT EXISTS idx_payments_status ON payments (status);
CREATE INDEX IF NOT EXISTS idx_payments_processed_at ON payments (processed_at DESC);
