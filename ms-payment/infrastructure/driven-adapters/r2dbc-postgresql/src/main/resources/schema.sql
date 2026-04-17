CREATE TABLE IF NOT EXISTS payments (
    id                    VARCHAR(36)   PRIMARY KEY,
    reference             VARCHAR(100)  NOT NULL UNIQUE,
    customer_email        VARCHAR(150)  NOT NULL,
    amount                NUMERIC(15,2) NOT NULL CHECK (amount >= 0),
    status                VARCHAR(30)   NOT NULL,
    payment_method        VARCHAR(50)   NOT NULL,
    payment_token_masked  VARCHAR(80),
    provider_response     VARCHAR(120),
    reason                VARCHAR(120),
    processed_at          TIMESTAMP     NOT NULL,
    refunded_at           TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_payments_status ON payments (status);
CREATE INDEX IF NOT EXISTS idx_payments_processed_at ON payments (processed_at DESC);
