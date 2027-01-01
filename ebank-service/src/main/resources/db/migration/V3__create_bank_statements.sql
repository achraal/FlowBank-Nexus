CREATE TABLE IF NOT EXISTS bank_statements (
    id              BIGSERIAL PRIMARY KEY,
    account_id      VARCHAR(255)   NOT NULL,
    customer_id     BIGINT         NOT NULL,
    period          VARCHAR(7)     NOT NULL,
    opening_balance NUMERIC(19, 2) NOT NULL,
    closing_balance NUMERIC(19, 2) NOT NULL,
    total_debit     NUMERIC(19, 2) NOT NULL,
    total_credit    NUMERIC(19, 2) NOT NULL,
    operation_count INTEGER        NOT NULL,
    generated_at    TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uk_statement_account_period UNIQUE (account_id, period)
    );

CREATE TABLE IF NOT EXISTS bank_statement_lines (
    id             BIGSERIAL PRIMARY KEY,
    statement_id   BIGINT         NOT NULL,
    operation_date TIMESTAMP WITH TIME ZONE,
    type           VARCHAR(20),
    amount         NUMERIC(19, 2),
    description    VARCHAR(255),
    CONSTRAINT fk_statement_lines_statement
    FOREIGN KEY (statement_id)
    REFERENCES bank_statements (id)
    ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_bank_statements_customer_period
    ON bank_statements (customer_id, period DESC);

CREATE INDEX IF NOT EXISTS idx_bank_statement_lines_statement
    ON bank_statement_lines (statement_id);
