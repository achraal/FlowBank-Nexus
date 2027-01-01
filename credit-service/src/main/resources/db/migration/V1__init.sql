CREATE TABLE IF NOT EXISTS credit_request (
    id BIGSERIAL PRIMARY KEY,
    reference VARCHAR(50) NOT NULL UNIQUE,
    amount NUMERIC(15, 2) NOT NULL,
    duration_months INTEGER NOT NULL,
    status VARCHAR(20) NOT NULL,
    decision_reason VARCHAR(500),
    user_sub VARCHAR(100) NOT NULL,
    customer_email VARCHAR(255),
    channel VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    decided_at TIMESTAMP,
    decided_by VARCHAR(100)
);

CREATE TABLE IF NOT EXISTS telegram_link (
    id BIGSERIAL PRIMARY KEY,
    user_sub VARCHAR(100) NOT NULL UNIQUE,
    customer_email VARCHAR(255),
    telegram_chat_id BIGINT UNIQUE,
    linking_code VARCHAR(20) UNIQUE,
    code_expires_at TIMESTAMP,
    verified_at TIMESTAMP
);
