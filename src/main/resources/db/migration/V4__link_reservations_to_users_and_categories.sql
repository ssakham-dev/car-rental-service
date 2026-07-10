ALTER TABLE reservations ADD COLUMN user_id UUID;
ALTER TABLE reservations ADD COLUMN vehicle_category_id UUID;
ALTER TABLE reservations ADD COLUMN vehicle_variant_id UUID;

UPDATE reservations
SET vehicle_category_id = (
    SELECT id FROM vehicle_categories WHERE code = reservations.vehicle_type
);

UPDATE reservations
SET user_id = '00000000-0000-0000-0000-000000000001'
WHERE user_id IS NULL;

ALTER TABLE reservations ALTER COLUMN user_id SET NOT NULL;
ALTER TABLE reservations ALTER COLUMN vehicle_category_id SET NOT NULL;

ALTER TABLE reservations ADD CONSTRAINT fk_reservations_user
    FOREIGN KEY (user_id) REFERENCES users(id);
ALTER TABLE reservations ADD CONSTRAINT fk_reservations_category
    FOREIGN KEY (vehicle_category_id) REFERENCES vehicle_categories(id);
ALTER TABLE reservations ADD CONSTRAINT fk_reservations_variant
    FOREIGN KEY (vehicle_variant_id) REFERENCES vehicle_variants(id);

ALTER TABLE reservations DROP COLUMN vehicle_type;

CREATE INDEX idx_reservations_user_id ON reservations (user_id);
CREATE INDEX idx_reservations_category_id ON reservations (vehicle_category_id);
