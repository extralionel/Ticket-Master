-- "order" is a reserved word in SQL, hence "orders"
CREATE TABLE orders
(
    id                  uuid PRIMARY KEY,
    buyer_email         varchar(254) NOT NULL,
    event_id            uuid         NOT NULL,
    created_at          timestamptz  NOT NULL,
    status              varchar(20)  NOT NULL,
    reserved_until      timestamptz,
    payment_reference   varchar(100),
    cancellation_reason varchar(500),
    status_changed_at   timestamptz,

    CONSTRAINT chk_orders_state_data CHECK (
        CASE status
            WHEN 'PENDING' THEN num_nonnulls(reserved_until, payment_reference, cancellation_reason, status_changed_at) = 0
            WHEN 'RESERVED' THEN reserved_until IS NOT NULL
                AND num_nonnulls(payment_reference, cancellation_reason, status_changed_at) = 0
            WHEN 'PAID' THEN payment_reference IS NOT NULL AND status_changed_at IS NOT NULL
                AND num_nonnulls(reserved_until, cancellation_reason) = 0
            WHEN 'CONFIRMED' THEN payment_reference IS NOT NULL AND status_changed_at IS NOT NULL
                AND num_nonnulls(reserved_until, cancellation_reason) = 0
            WHEN 'CANCELLED' THEN cancellation_reason IS NOT NULL AND status_changed_at IS NOT NULL
                AND num_nonnulls(reserved_until, payment_reference) = 0
            WHEN 'EXPIRED' THEN status_changed_at IS NOT NULL
                AND num_nonnulls(reserved_until, payment_reference, cancellation_reason) = 0
            ELSE false
            END)
);

CREATE INDEX idx_orders_event_id ON orders (event_id);
CREATE INDEX idx_orders_buyer_email ON orders (buyer_email);

-- Order lines are value objects: no id of their own, identified by (order, ticket type)
CREATE TABLE order_line
(
    order_id         uuid           NOT NULL REFERENCES orders (id) ON DELETE CASCADE,
    ticket_type_id   uuid           NOT NULL,
    ticket_type_name varchar(50)    NOT NULL,
    unit_price       numeric(10, 2) NOT NULL CHECK (unit_price >= 0),
    quantity         integer        NOT NULL CHECK (quantity BETWEEN 1 AND 6),
    PRIMARY KEY (order_id, ticket_type_id)
);