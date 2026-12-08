-- Optimistic locking on orders: the expiry job and the EventCancelled listener
-- can touch the same order at the same moment
ALTER TABLE orders ADD COLUMN version bigint NOT NULL DEFAULT 0;

-- Only RESERVED orders can expire. A partial index contains just those rows:
-- it stays small however many confirmed or cancelled orders accumulate
CREATE INDEX idx_orders_reserved_until ON orders (reserved_until) WHERE status = 'RESERVED';