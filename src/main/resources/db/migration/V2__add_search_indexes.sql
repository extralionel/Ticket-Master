-- Default listing: WHERE status = ? ORDER BY starts_at. One index covers both the filter and the sort
CREATE INDEX idx_event_status_starts_at ON event (status, starts_at);

-- The query filters on lower(city), so the index must be on the same expression
CREATE INDEX idx_venue_lower_city ON venue (lower(city));

-- Note: "name LIKE '%java%'" cannot use a B-tree index (leading wildcard).
-- If text search becomes slow: pg_trgm extension + a GIN trigram index.