CREATE TABLE ticket_stock
(
    ticket_type_id uuid PRIMARY KEY,
    event_id       uuid    NOT NULL,
    quota          integer NOT NULL CHECK (quota > 0),
    reserved       integer NOT NULL DEFAULT 0 CHECK (reserved >= 0),
    sold           integer NOT NULL DEFAULT 0 CHECK (sold >= 0),
    -- Prevent overselling, last line of defense
    CONSTRAINT chk_ticket_stock_within_quota CHECK (reserved + sold <= quota)
);

CREATE INDEX idx_ticket_stock_event_id ON ticket_stock (event_id);

CREATE TABLE stock_reservation
(
    order_id       uuid        NOT NULL,
    ticket_type_id uuid        NOT NULL REFERENCES ticket_stock (ticket_type_id),
    quantity       integer     NOT NULL CHECK (quantity > 0),
    expires_at     timestamptz NOT NULL,
    PRIMARY KEY (order_id, ticket_type_id)
);

CREATE INDEX idx_stock_reservation_expires_at ON stock_reservation (expires_at);