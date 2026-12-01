CREATE TABLE IF NOT EXISTS store_settings (
    id INTEGER PRIMARY KEY CHECK (id = 1),
    store_name VARCHAR(80) NOT NULL CHECK (CHAR_LENGTH(TRIM(store_name)) > 0),
    business_type VARCHAR(60) NOT NULL DEFAULT ''
);
