-- Demo users (passwords: demo123 / admin123)
INSERT INTO users (id, email, password_hash, display_name, role) VALUES
    ('00000000-0000-0000-0000-000000000001', 'demo@rental.com',
     '$2y$10$5zomE1sNJPDbPbYOTgt4UeqU3qDAbjgDMHLog5vxG98qTqTLXJKLy', 'Demo User', 'CUSTOMER'),
    ('00000000-0000-0000-0000-000000000002', 'admin@rental.com',
     '$2y$10$A7VH/YOPYtoA8xAEKocD1eUrk4fC2G0YF5nt5cAFy7SRQuWUSmgKa', 'Admin User', 'ADMIN');

-- Vehicle categories from requirements
INSERT INTO vehicle_categories (id, code, name, description, pricing_strategy_type) VALUES
    ('10000000-0000-0000-0000-000000000001', 'SEDAN', 'Sedan', 'Standard sedan rental', 'RULE_BASED'),
    ('10000000-0000-0000-0000-000000000002', 'SUV', 'SUV', 'Sport utility vehicle rental', 'RULE_BASED'),
    ('10000000-0000-0000-0000-000000000003', 'VAN', 'Van', 'Van rental with cleaning fee', 'RULE_BASED'),
    ('10000000-0000-0000-0000-000000000004', 'PICKUP_TRUCK', 'Pickup Truck', 'Pickup truck rental', 'RULE_BASED');

-- Pricing rules matching requirement document
INSERT INTO pricing_rules (id, target_type, target_id, rule_type, parameters, priority) VALUES
    ('20000000-0000-0000-0000-000000000001', 'CATEGORY', '10000000-0000-0000-0000-000000000001',
     'TIERED_DAILY_RATE', '{"thresholdDays":10,"shortRate":20,"longRate":15}', 1),
    ('20000000-0000-0000-0000-000000000002', 'CATEGORY', '10000000-0000-0000-0000-000000000002',
     'FLAT_DAILY_RATE', '{"rate":15}', 1),
    ('20000000-0000-0000-0000-000000000003', 'CATEGORY', '10000000-0000-0000-0000-000000000002',
     'MILEAGE_SURCHARGE', '{"ratePerMile":0.50}', 2),
    ('20000000-0000-0000-0000-000000000004', 'CATEGORY', '10000000-0000-0000-0000-000000000003',
     'FLAT_DAILY_RATE', '{"rate":22}', 1),
    ('20000000-0000-0000-0000-000000000005', 'CATEGORY', '10000000-0000-0000-0000-000000000003',
     'PERCENTAGE_FEE', '{"percent":10,"label":"cleaning"}', 2),
    ('20000000-0000-0000-0000-000000000006', 'CATEGORY', '10000000-0000-0000-0000-000000000004',
     'FLAT_DAILY_RATE', '{"rate":30}', 1),
    ('20000000-0000-0000-0000-000000000007', 'CATEGORY', '10000000-0000-0000-0000-000000000004',
     'CONDITIONAL_PERCENTAGE_FEE', '{"percent":10,"condition":"LICENSE_YEARS_LT","threshold":3}', 2);
