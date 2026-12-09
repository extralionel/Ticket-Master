ALTER TABLE orders ADD COLUMN buyer_id uuid NOT NULL DEFAULT '00000000-0000-0000-0000-000000000000';
ALTER TABLE orders ALTER COLUMN buyer_id DROP DEFAULT;

-- "My orders": WHERE buyer_id = ? ORDER BY created_at DESC LIMIT n, served by one index
CREATE INDEX idx_orders_buyer_created ON orders (buyer_id, created_at DESC);