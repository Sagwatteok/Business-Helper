CREATE TABLE IF NOT EXISTS products (
    product_id VARCHAR(36) PRIMARY KEY,
    product_name VARCHAR NOT NULL CHECK (CHAR_LENGTH(TRIM(product_name)) > 0),
    category VARCHAR(20) NOT NULL,
    sale_price BIGINT NOT NULL CHECK (sale_price >= 0),
    estimated_cost BIGINT NOT NULL CHECK (estimated_cost >= 0),
    sale_status VARCHAR(8) NOT NULL CHECK (CASE sale_status WHEN 'active' THEN TRUE WHEN 'inactive' THEN TRUE ELSE FALSE END)
);

CREATE TABLE IF NOT EXISTS sales (
    sale_id VARCHAR(36) PRIMARY KEY,
    sale_date TIMESTAMP(9) NOT NULL,
    product_name VARCHAR NOT NULL CHECK (CHAR_LENGTH(TRIM(product_name)) > 0),
    quantity INT NOT NULL CHECK (quantity > 0),
    amount BIGINT NOT NULL CHECK (amount > 0),
    order_no VARCHAR NOT NULL DEFAULT '',
    order_channel VARCHAR NOT NULL DEFAULT ''
);

CREATE TABLE IF NOT EXISTS expenses (
    expense_id VARCHAR(36) PRIMARY KEY,
    expense_date DATE NOT NULL,
    category VARCHAR(20) NOT NULL,
    description VARCHAR NOT NULL CHECK (CHAR_LENGTH(TRIM(description)) > 0),
    amount BIGINT NOT NULL CHECK (amount > 0),
    memo VARCHAR NOT NULL DEFAULT ''
);

CREATE TABLE IF NOT EXISTS store_settings (
    id INTEGER PRIMARY KEY CHECK (id = 1),
    store_name VARCHAR(80) NOT NULL CHECK (CHAR_LENGTH(TRIM(store_name)) > 0),
    business_type VARCHAR(60) NOT NULL DEFAULT ''
);
