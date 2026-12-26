ALTER TABLE orders
    ADD COLUMN tracking_token UUID,
    ADD COLUMN estimated_minutes INTEGER,
    ADD CONSTRAINT orders_estimated_minutes_check CHECK (estimated_minutes IN (15, 30, 45, 90, 120));