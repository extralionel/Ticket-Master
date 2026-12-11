package io.moji.conference.orders.domain;

import io.moji.conference.orders.domain.exception.OrderException;
import java.time.Instant;
import java.util.Objects;

public sealed interface OrderStatus {

  record Pending() implements OrderStatus {

  }

  record Reserved(Instant reservedUntil) implements OrderStatus {

    public Reserved {
      Objects.requireNonNull(reservedUntil, "reservedUntil must be not null");
    }
  }

  /**
   * Semantic lock: a payment SAGA is in flight. Keeps the reservation's end (valid when the
   * buyer paid) and when payment was requested. The expiry job ignores this state on purpose.
   */
  record AwaitingPayment(Instant reservedUntil, Instant requestedAt) implements OrderStatus {

    public AwaitingPayment {
      Objects.requireNonNull(reservedUntil, "reservedUntil must not be null");
      Objects.requireNonNull(requestedAt, "requestedAt must not be null");
    }
  }

  record Paid(String paymentReference, Instant paidAt) implements OrderStatus {

    public Paid {
      requireText(paymentReference, "Payment reference");
      Objects.requireNonNull(paidAt, "paidAt must not be null");
    }
  }

  /**
   * Keeps the payment reference: it is still true, and needed for refunds later.
   */
  record Confirmed(String paymentReference, Instant confirmedAt) implements OrderStatus {
    public Confirmed {
      requireText(paymentReference, "Payment reference");
      Objects.requireNonNull(confirmedAt, "confirmedAt must not be null");
    }
  }

  record Cancelled(String reason, Instant cancelledAt) implements OrderStatus {
    public Cancelled {
      requireText(reason, "Cancellation reason");
      Objects.requireNonNull(cancelledAt, "cancelledAt must not be null");
    }
  }

  record Expired(Instant expiredAt) implements OrderStatus {
    public Expired {
      Objects.requireNonNull(expiredAt, "expiredAt must not be null");
    }
  }

  private static void requireText(String value, String field) {
    if (value == null || value.isBlank()) {
      throw new OrderException(field + " must not be blank");
    }
  }
}

