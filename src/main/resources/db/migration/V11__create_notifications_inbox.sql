-- Inbox (idempotent consumer), task 5.3. A row = "this consumer already processed this message".
-- Inserted in the SAME transaction as the side effect: if processing fails, the row rolls back
-- and the retry isn't mistaken for a duplicate.
CREATE TABLE notifications_inbox
(
    -- Several listeners can share the table: each one deduplicates on its own
    consumer     varchar(64) NOT NULL,
    message_id   uuid        NOT NULL,
    processed_at timestamptz NOT NULL DEFAULT now(),
    PRIMARY KEY (consumer, message_id)
);

-- For the cleanup job only
CREATE INDEX idx_notifications_inbox_processed_at ON notifications_inbox (processed_at);