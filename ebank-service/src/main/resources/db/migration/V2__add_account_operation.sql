CREATE TABLE IF NOT EXISTS account_operation (
    id BIGSERIAL PRIMARY KEY,
    account_id VARCHAR(255) NOT NULL REFERENCES bank_account(id) ON DELETE CASCADE,
    type VARCHAR(20) NOT NULL,
    amount NUMERIC(15, 2) NOT NULL,
    description VARCHAR(255),
    operation_date TIMESTAMP NOT NULL
);
