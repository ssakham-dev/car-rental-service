CREATE TABLE users (
    id              UUID            PRIMARY KEY,
    email           VARCHAR(255)    NOT NULL UNIQUE,
    password_hash   VARCHAR(255)    NOT NULL,
    display_name    VARCHAR(255)    NOT NULL,
    role            VARCHAR(20)     NOT NULL CHECK (role IN ('CUSTOMER', 'ADMIN')),
    active          BOOLEAN         NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE vehicle_categories (
    id                      UUID            PRIMARY KEY,
    code                    VARCHAR(50)     NOT NULL UNIQUE,
    name                    VARCHAR(255)    NOT NULL,
    description             VARCHAR(500),
    pricing_strategy_type   VARCHAR(50)     NOT NULL DEFAULT 'RULE_BASED',
    active                  BOOLEAN         NOT NULL DEFAULT TRUE,
    created_at              TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at              TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE vehicle_variants (
    id              UUID            PRIMARY KEY,
    category_id     UUID            NOT NULL REFERENCES vehicle_categories(id),
    code            VARCHAR(50)     NOT NULL,
    name            VARCHAR(255)    NOT NULL,
    active          BOOLEAN         NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (category_id, code)
);

CREATE TABLE pricing_rules (
    id              UUID            PRIMARY KEY,
    target_type     VARCHAR(20)     NOT NULL CHECK (target_type IN ('CATEGORY', 'VARIANT')),
    target_id       UUID            NOT NULL,
    rule_type       VARCHAR(50)     NOT NULL,
    parameters      TEXT            NOT NULL,
    priority        INTEGER         NOT NULL DEFAULT 0,
    active          BOOLEAN         NOT NULL DEFAULT TRUE,
    effective_from  DATE,
    effective_to    DATE,
    created_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_pricing_rules_target ON pricing_rules (target_type, target_id);
CREATE INDEX idx_vehicle_variants_category ON vehicle_variants (category_id);
