package io.moji.conference.payments.adapter.out.outbox;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Public contract on ticketflow.payments.v1. Only add fields.
 */
public record PaymentSucceeded(UUID paymentId, UUID orderId, String reference, BigDecimal amount,
                               String currency, Instant occurredAt) {

}