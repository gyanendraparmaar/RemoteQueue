CREATE TABLE payment_orders (
    id                  BIGSERIAL PRIMARY KEY,
    customer_id         BIGINT      NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    queue_entry_id      BIGINT      REFERENCES queue_entries(id) ON DELETE SET NULL,
    business_id         BIGINT      NOT NULL REFERENCES businesses(id) ON DELETE CASCADE,
    razorpay_order_id   VARCHAR(100) UNIQUE,
    razorpay_payment_id VARCHAR(100),
    amount_paise        INTEGER     NOT NULL,
    currency            VARCHAR(10) NOT NULL DEFAULT 'INR',
    status              VARCHAR(20) NOT NULL DEFAULT 'CREATED',
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    paid_at             TIMESTAMPTZ
);

CREATE INDEX idx_payment_customer ON payment_orders(customer_id);
CREATE INDEX idx_payment_razorpay ON payment_orders(razorpay_order_id);

ALTER TABLE businesses ADD COLUMN priority_fee_paise INTEGER DEFAULT 0;

ALTER TABLE queue_entries ADD COLUMN is_priority BOOLEAN DEFAULT FALSE;

ALTER TABLE users ADD COLUMN telegram_chat_id BIGINT;
CREATE INDEX idx_users_telegram ON users(telegram_chat_id);
