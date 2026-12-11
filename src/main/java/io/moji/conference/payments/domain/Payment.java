package io.moji.conference.payments.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** One charge attempt for one order. Immutable: in 6.2 a refund is a new fact, not an update. */
public record Payment(UUID id, UUID orderId, BigDecimal amount, String currency,
    ChargeResult result, Instant createdAt) {

  public Payment {
    Objects.requireNonNull(id, "id must not be null");
    Objects.requireNonNull(orderId, "orderId must not be null");
    Objects.requireNonNull(amount, "amount must not be null");
    Objects.requireNonNull(result, "result must not be null");
    Objects.requireNonNull(createdAt, "createdAt must not be null");
    if (amount.signum() < 0) {
      throw new IllegalArgumentException("amount must not be negative");
    }
    if (currency == null || currency.length() != 3) {
      throw new IllegalArgumentException("currency must be an ISO-4217 code");
    }
  }

  public static Payment record(UUID orderId, BigDecimal amount, String currency,
      ChargeResult result, Instant now) {
    return new Payment(UUID.randomUUID(), orderId, amount, currency, result, now);
  }
}