package io.moji.conference.orders.api.events;

import java.time.Instant;
import java.util.UUID;

/** Paid and tickets sold: the end of the happy path of the payment SAGA. */
public record OrderConfirmed(
    UUID orderId,
    UUID eventId,
    String buyerEmail,
    String paymentReference,
    Instant occurredAt) {
}