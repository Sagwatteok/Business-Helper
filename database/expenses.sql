CREATE TABLE IF NOT EXISTS expenses (
    expense_id VARCHAR(36) PRIMARY KEY,
    expense_date DATE NOT NULL,
    category VARCHAR(20) NOT NULL,
    description VARCHAR NOT NULL CHECK (CHAR_LENGTH(TRIM(description)) > 0),
    amount BIGINT NOT NULL CHECK (amount > 0),
    memo VARCHAR NOT NULL DEFAULT ''
);
