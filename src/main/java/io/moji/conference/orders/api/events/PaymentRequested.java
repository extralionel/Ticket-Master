package io.moji.conference.orders.api.events;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * The buyer wants to pay this order. Payments reacts by charging the card.
 * cardToken is a gateway token, never a card number (question 5 of the task).
 */
public record PaymentRequested(
    UUID orderId,
    UUID buyerId,
    BigDecimal amount,
    String currency,
    String cardToken,
    Instant occurredAt) {
}