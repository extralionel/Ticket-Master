-- Optimistic locking: every UPDATE checks and increments the version.
-- A concurrent change makes "WHERE version = ?" match 0 rows, and Hibernate fails the write
ALTER TABLE ticket_stock ADD COLUMN version bigint NOT NULL DEFAULT 0;