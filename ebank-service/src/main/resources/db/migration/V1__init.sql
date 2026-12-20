CREATE TABLE IF NOT EXISTS bank_account (
    id VARCHAR(255) PRIMARY KEY,
    balance DOUBLE PRECISION NOT NULL,
    created_at TIMESTAMP,
    type VARCHAR(50),
    customer_id BIGINT NOT NULL
);
