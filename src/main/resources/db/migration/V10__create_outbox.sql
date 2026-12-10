-- Debezium reads the inserts from the WAL and publishes them to Kafka.
-- Column names are the Debezium Outbox Event Router defaults: almost no router config needed.
CREATE TABLE outbox
(
    -- Unique per message: Debezium sends it as the "id" header, consumers deduplicate with it (5.3)
    id            uuid PRIMARY KEY,
    -- Routes to the topic: 'orders' -> ticketflow.orders.v1
    aggregatetype varchar(64) NOT NULL,
    -- Becomes the Kafka key: every event of one order goes to the same partition, in order
    aggregateid   varchar(64) NOT NULL,
    -- Logical message type (orderPlaced, ...): goes out as the __TypeId__ header
    type          varchar(64) NOT NULL,
    payload       jsonb       NOT NULL,
    occurred_at   timestamptz NOT NULL DEFAULT now()
);

-- Only for the cleanup job (DELETE ... WHERE occurred_at < ?). Debezium never queries the table
CREATE INDEX idx_outbox_occurred_at ON outbox (occurred_at);