package io.moji.conference.payments.adapter.out.outbox;

import java.time.Instant;
import java.util.UUID;

/** Public contract on ticketflow.payments.v1. Only add fields. */
public record PaymentFailed(UUID paymentId, UUID orderId, String reason, Instant occurredAt) {
}