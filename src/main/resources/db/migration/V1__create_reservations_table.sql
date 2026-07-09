CREATE TABLE reservations (
    id              UUID            PRIMARY KEY,
    vehicle_type    VARCHAR(20)     NOT NULL CHECK (vehicle_type IN ('SEDAN', 'SUV', 'VAN', 'PICKUP_TRUCK')),
    days            INTEGER         NOT NULL CHECK (days > 0),
    daily_mileage   INTEGER         NOT NULL CHECK (daily_mileage >= 0),
    license_years   INTEGER         NOT NULL CHECK (license_years >= 0),
    total_price     NUMERIC(10, 2)  NOT NULL,
    status          VARCHAR(20)     NOT NULL CHECK (status IN ('ACTIVE', 'CANCELLED')),
    created_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_reservations_status ON reservations (status);
