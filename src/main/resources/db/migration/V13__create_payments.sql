-- Payments module. Its own tables only: in 6.4 they move to the payments service's database.
CREATE TABLE payments
(
    id                uuid PRIMARY KEY,
    -- One payment per order, enforced by the database: even if two PaymentRequested slip past
    -- the inbox (different message ids), the second insert fails instead of charging twice
    order_id          uuid           NOT NULL UNIQUE,
    amount            numeric(10, 2) NOT NULL CHECK (amount >= 0),
    currency          char(3)        NOT NULL,
    status            varchar(20)    NOT NULL,
    gateway_reference varchar(100),
    failure_reason    varchar(500),
    created_at        timestamptz    NOT NULL,
    CONSTRAINT chk_payments_result CHECK (
        (status = 'SUCCEEDED' AND gateway_reference IS NOT NULL AND failure_reason IS NULL)
            OR (status = 'DECLINED' AND failure_reason IS NOT NULL AND gateway_reference IS NULL))
);

-- Outbox of the payments module: same shape as orders' outbox, read by the same connector
CREATE TABLE payments_outbox
(
    id            uuid PRIMARY KEY,
    aggregatetype varchar(64) NOT NULL,
    aggregateid   varchar(64) NOT NULL,
    type          varchar(64) NOT NULL,
    payload       jsonb       NOT NULL,
    occurred_at   timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE payments_inbox
(
    consumer     varchar(64) NOT NULL,
    message_id   uuid        NOT NULL,
    processed_at timestamptz NOT NULL DEFAULT now(),
    PRIMARY KEY (consumer, message_id)
);