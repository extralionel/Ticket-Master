-- AWAITING_PAYMENT, the semantic lock of the payment SAGA.
-- It keeps reserved_until (the reservation that was valid when the buyer paid) and
-- status_changed_at (when payment was requested).
-- The expiry job only selects status = 'RESERVED' (and the partial index from V7 only contains
-- those rows): an order waiting for its payment can never expire underneath the SAGA.
ALTER TABLE orders DROP CONSTRAINT chk_orders_state_data;
ALTER TABLE orders
    ADD CONSTRAINT chk_orders_state_data CHECK (
        CASE status
            WHEN 'PENDING' THEN num_nonnulls(reserved_until, payment_reference, cancellation_reason,
                                             status_changed_at) = 0
            WHEN 'RESERVED' THEN reserved_until IS NOT NULL
                AND num_nonnulls(payment_reference, cancellation_reason, status_changed_at) = 0
            WHEN 'AWAITING_PAYMENT' THEN reserved_until IS NOT NULL AND
                                         status_changed_at IS NOT NULL
                AND num_nonnulls(payment_reference, cancellation_reason) = 0
            WHEN 'PAID' THEN payment_reference IS NOT NULL AND status_changed_at IS NOT NULL
                AND num_nonnulls(reserved_until, cancellation_reason) = 0
            WHEN 'CONFIRMED' THEN payment_reference IS NOT NULL AND status_changed_at IS NOT NULL
                AND num_nonnulls(reserved_until, cancellation_reason) = 0
            WHEN 'CANCELLED' THEN cancellation_reason IS NOT NULL AND status_changed_at IS NOT NULL
                AND num_nonnulls(reserved_until, payment_reference) = 0
            WHEN 'EXPIRED' THEN status_changed_at IS NOT NULL
                AND num_nonnulls(reserved_until, payment_reference, cancellation_reason) = 0
            ELSE false
            END);

-- Inbox of the orders module (consumer of ticketflow.payments.v1)
CREATE TABLE orders_inbox
(
    consumer     varchar(64) NOT NULL,
    message_id   uuid        NOT NULL,
    processed_at timestamptz NOT NULL DEFAULT now(),
    PRIMARY KEY (consumer, message_id)
);