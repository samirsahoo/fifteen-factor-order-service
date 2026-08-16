-- Factor 12 (Admin Processes): schema changes are an explicit, versioned,
-- one-off admin task (this migration), run by Flyway on startup - never a
-- developer's local `ddl-auto: update` silently reshaping the database.
-- ANSI-portable so it applies unmodified to H2 (default profile) and
-- PostgreSQL (docker/prod profiles) - factor 10, environment parity.
CREATE TABLE orders (
    id               VARCHAR(36)   NOT NULL PRIMARY KEY,
    sku              VARCHAR(255)  NOT NULL,
    quantity         INT           NOT NULL,
    unit_price_cents BIGINT        NOT NULL,
    currency         VARCHAR(3)    NOT NULL,
    status           VARCHAR(20)   NOT NULL,
    created_at       TIMESTAMP     NOT NULL,
    cancelled_at      TIMESTAMP
);

CREATE INDEX idx_orders_status ON orders (status);
